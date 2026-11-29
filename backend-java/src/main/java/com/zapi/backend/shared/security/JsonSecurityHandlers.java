package com.zapi.backend.shared.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Respuestas JSON de Spring Security, con los mismos mensajes que el backend Node.js:
 *
 *  - 401 cuando falta el token o es inválido   -> { "message": "No autorizado" } / "Token inválido o expirado"
 *  - 403 cuando el usuario no es ADMIN          -> { "message": "No tenés permisos para realizar esta operación" }
 *
 * (Estos errores ocurren en el filtro de seguridad, ANTES de llegar al controller, por eso no
 * pasan por el GlobalExceptionHandler.)
 */
public final class JsonSecurityHandlers {

    private JsonSecurityHandlers() {
    }

    /** Se ejecuta cuando una ruta protegida recibe una petición sin autenticación válida (401). */
    public static class Unauthorized implements AuthenticationEntryPoint {
        @Override
        public void commence(HttpServletRequest request,
                             HttpServletResponse response,
                             AuthenticationException authException) throws IOException {
            Object reason = request.getAttribute(JwtAuthenticationFilter.AUTH_ERROR_ATTRIBUTE);
            String message = reason != null ? reason.toString() : "No autorizado";
            write(response, HttpServletResponse.SC_UNAUTHORIZED, message);
        }
    }

    /** Se ejecuta cuando el usuario está autenticado pero no tiene el rol necesario (403). */
    public static class Forbidden implements AccessDeniedHandler {
        @Override
        public void handle(HttpServletRequest request,
                           HttpServletResponse response,
                           AccessDeniedException accessDeniedException) throws IOException {
            write(response, HttpServletResponse.SC_FORBIDDEN, "No tenés permisos para realizar esta operación");
        }
    }

    private static void write(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        String escaped = message.replace("\\", "\\\\").replace("\"", "\\\"");
        response.getWriter().write("{\"message\":\"" + escaped + "\"}");
    }
}
