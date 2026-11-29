package com.zapi.backend.shared.security;

import com.zapi.backend.shared.config.AppProperties;
import com.zapi.backend.users.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Crea y valida los JSON Web Tokens.
 *
 * El token es compatible con el que generaba el backend Node.js (jsonwebtoken):
 *  - algoritmo HS256 firmado con JWT_SECRET,
 *  - "sub" = id del usuario (como texto),
 *  - claim "role" = ADMIN o EMPLOYEE,
 *  - "exp" según JWT_EXPIRES_IN (por defecto 8 horas).
 */
@Service
public class JwtService {

    private static final Pattern DURATION = Pattern.compile("^(\\d+)\\s*(ms|s|m|h|d|w)?$");

    private final SecretKey key;
    private final Duration expiration;
    private final Clock clock;

    public JwtService(AppProperties properties, Clock clock) {
        String secret = properties.jwt() == null ? null : properties.jwt().secret();

        // Fallamos al iniciar si falta la clave: nunca debe haber un JWT firmado con una clave vacía.
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET no está configurada");
        }
        // HS256 exige una clave de al menos 256 bits (32 bytes).
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres");
        }

        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = parseDuration(properties.jwt().expiresIn());
        this.clock = clock;
    }

    /** Genera el token que se devuelve en el login. */
    public String generateToken(Integer userId, Role role) {
        Instant now = clock.instant();

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expiration)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Verifica firma y vencimiento, y devuelve los datos del usuario.
     *
     * @throws InvalidTokenException si el token es inválido, está vencido o su contenido no es correcto.
     */
    public AuthenticatedUser validateToken(String token) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(key)
                    .clock(() -> Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidTokenException("Token inválido o expirado");
        }

        // Validamos el contenido igual que el authMiddleware de Node.
        Role role = parseRole(claims.get("role", String.class));
        Integer userId = parseUserId(claims.getSubject());

        if (role == null || userId == null) {
            throw new InvalidTokenException("Token inválido");
        }

        return new AuthenticatedUser(userId, role);
    }

    private static Role parseRole(String value) {
        if ("ADMIN".equals(value)) return Role.ADMIN;
        if ("EMPLOYEE".equals(value)) return Role.EMPLOYEE;
        return null;
    }

    private static Integer parseUserId(String subject) {
        if (subject == null) return null;
        try {
            int id = Integer.parseInt(subject);
            return id > 0 ? id : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Interpreta el mismo formato de duración que jsonwebtoken: "8h", "30m", "1d", "45s", "2w".
     * Un número sin unidad se interpreta en segundos.
     */
    static Duration parseDuration(String value) {
        if (value == null || value.isBlank()) {
            return Duration.ofHours(8);
        }
        Matcher matcher = DURATION.matcher(value.trim().toLowerCase());
        if (!matcher.matches()) {
            throw new IllegalStateException("JWT_EXPIRES_IN tiene un formato inválido: use por ejemplo 8h, 30m o 1d");
        }
        long amount = Long.parseLong(matcher.group(1));
        String unit = matcher.group(2) == null ? "s" : matcher.group(2);

        return switch (unit) {
            case "ms" -> Duration.ofMillis(amount);
            case "s" -> Duration.ofSeconds(amount);
            case "m" -> Duration.ofMinutes(amount);
            case "h" -> Duration.ofHours(amount);
            case "d" -> Duration.ofDays(amount);
            case "w" -> Duration.ofDays(amount * 7);
            default -> throw new IllegalStateException("Unidad de tiempo no soportada: " + unit);
        };
    }

    /** Error de token. Lo usa el filtro para responder 401 con el mensaje correcto. */
    public static class InvalidTokenException extends RuntimeException {
        public InvalidTokenException(String message) {
            super(message);
        }
    }
}
