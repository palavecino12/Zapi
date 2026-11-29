package com.zapi.backend.dto.auth;

/**
 * Respuesta del login: { "token": "eyJ...", "user": { "id": 1, "username": "admin", "role": "ADMIN" } }
 */
public record LoginResponse(String token, UserResponse user) {
}
