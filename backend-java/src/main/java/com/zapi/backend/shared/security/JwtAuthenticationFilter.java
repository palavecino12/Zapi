package com.zapi.backend.shared.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro que se ejecuta UNA vez por petición, antes de llegar al controller.
 * Es el equivalente al authMiddleware de Node:
 *
 *  1. Lee el header "Authorization: Bearer <token>".
 *  2. Si el token es válido, guarda el usuario (id + rol) en el SecurityContext.
 *  3. Si es inválido, NO corta la petición: deja anotado el motivo. Luego Spring Security decide:
 *     - en una ruta pública la petición sigue normalmente,
 *     - en una ruta protegida responde 401 con ese motivo (ver RestAuthenticationEntryPoint).
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Atributo de la petición donde se guarda el motivo por el que el token fue rechazado. */
    public static final String AUTH_ERROR_ATTRIBUTE = "zapi.auth.error";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            String token = authorization.substring(BEARER_PREFIX.length()).trim();

            try {
                AuthenticatedUser user = jwtService.validateToken(token);

                // Spring Security trabaja con "authorities"; el prefijo ROLE_ permite usar hasRole("ADMIN").
                var authentication = new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + user.role().name()))
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (JwtService.InvalidTokenException ex) {
                SecurityContextHolder.clearContext();
                request.setAttribute(AUTH_ERROR_ATTRIBUTE, ex.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}
