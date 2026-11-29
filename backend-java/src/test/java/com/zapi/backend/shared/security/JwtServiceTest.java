package com.zapi.backend.shared.security;

import com.zapi.backend.shared.config.AppProperties;
import com.zapi.backend.users.Role;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test UNITARIO (sin Spring): se crea JwtService a mano con un reloj fijo.
 */
class JwtServiceTest {

    private static final String SECRET = "una-clave-secreta-de-prueba-con-mas-de-32-caracteres";
    private static final Instant NOW = Instant.parse("2026-11-20T15:00:00Z");

    private static JwtService service(String secret, String expiresIn, Instant now) {
        AppProperties properties = new AppProperties(null, null, null, null,
                new AppProperties.Jwt(secret, expiresIn), null, null);
        return new JwtService(properties, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void generaYValidaUnToken() {
        JwtService jwt = service(SECRET, "8h", NOW);

        String token = jwt.generateToken(7, Role.ADMIN);
        AuthenticatedUser user = jwt.validateToken(token);

        assertThat(user.id()).isEqualTo(7);
        assertThat(user.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    void tokenVencidoEsRechazado() {
        String token = service(SECRET, "8h", NOW).generateToken(7, Role.ADMIN);

        JwtService nueveHorasDespues = service(SECRET, "8h", NOW.plus(Duration.ofHours(9)));

        assertThatThrownBy(() -> nueveHorasDespues.validateToken(token))
                .isInstanceOf(JwtService.InvalidTokenException.class)
                .hasMessage("Token inválido o expirado");
    }

    @Test
    void tokenFirmadoConOtraClaveEsRechazado() {
        String token = service("otra-clave-secreta-distinta-de-mas-de-32-caracteres", "8h", NOW)
                .generateToken(7, Role.ADMIN);

        assertThatThrownBy(() -> service(SECRET, "8h", NOW).validateToken(token))
                .isInstanceOf(JwtService.InvalidTokenException.class);
    }

    @Test
    void claveCortaImpideIniciar() {
        assertThatThrownBy(() -> service("corta", "8h", NOW))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32");
    }

    @Test
    void claveVaciaImpideIniciar() {
        assertThatThrownBy(() -> service("", "8h", NOW))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("JWT_SECRET no está configurada");
    }

    @Test
    void interpretaLaDuracionComoJsonwebtoken() {
        assertThat(JwtService.parseDuration("8h")).isEqualTo(Duration.ofHours(8));
        assertThat(JwtService.parseDuration("30m")).isEqualTo(Duration.ofMinutes(30));
        assertThat(JwtService.parseDuration("1d")).isEqualTo(Duration.ofDays(1));
        assertThat(JwtService.parseDuration("45")).isEqualTo(Duration.ofSeconds(45));
        assertThat(JwtService.parseDuration(null)).isEqualTo(Duration.ofHours(8));
        assertThatThrownBy(() -> JwtService.parseDuration("ocho horas"))
                .isInstanceOf(IllegalStateException.class);
    }
}
