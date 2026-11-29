package com.zapi.backend.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

/**
 * Body de POST /api/auth/login  ->  { "username": "admin", "password": "********" }
 */
public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio")
        String username,

        @NotEmpty(message = "La contraseña es obligatoria")
        String password
) {
}
