package com.zapi.backend.controller;

import com.zapi.backend.IntegrationTestSupport;
import com.zapi.backend.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Login, sesión (/me) y acceso a rutas protegidas.
 */
class AuthControllerTest extends IntegrationTestSupport {

    @Test
    void loginConCredencialesCorrectasDevuelveTokenYUsuario() throws Exception {
        createUser("admin", "admin12345", Role.ADMIN, true);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "username": "  admin ", "password": "admin12345" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andExpect(jsonPath("$.user.username").value("admin"))
                .andExpect(jsonPath("$.user.role").value("ADMIN"))
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist());
    }

    @Test
    void loginConContraseniaIncorrectaDevuelve401() throws Exception {
        createUser("admin", "admin12345", Role.ADMIN, true);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "username": "admin", "password": "otra-clave" }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Usuario o contraseña incorrectos"));
    }

    @Test
    void loginDeUsuarioInactivoDevuelve401() throws Exception {
        createUser("viejo", "clave12345", Role.ADMIN, false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "username": "viejo", "password": "clave12345" }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Usuario o contraseña incorrectos"));
    }

    @Test
    void loginSinUsuarioDevuelve400ConMensaje() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "username": "   ", "password": "x" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El usuario es obligatorio"));
    }

    @Test
    void meConTokenValidoDevuelveElUsuario() throws Exception {
        mockMvc.perform(get("/api/auth/me").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.username").value("admin"))
                .andExpect(jsonPath("$.user.role").value("ADMIN"));
    }

    @Test
    void meSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("No autorizado"));
    }

    @Test
    void meConTokenInvalidoDevuelve401() throws Exception {
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer token.falso.123"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Token inválido o expirado"));
    }

    @Test
    void empleadoNoPuedeEntrarARutasDeAdministrador() throws Exception {
        mockMvc.perform(get("/api/products/all").header("Authorization", employeeToken()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("No tenés permisos para realizar esta operación"));
    }

    @Test
    void empleadoSiPuedeConsultarSuSesion() throws Exception {
        mockMvc.perform(get("/api/auth/me").header("Authorization", employeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("EMPLOYEE"));
    }
}
