package com.zapi.backend.auth.dto;

/**
 * Respuesta del login: { "token": "eyJ...", "user": { "id": 1, "username": "admin", "role": "ADMIN" } }
 */
public record LoginResponse(String token, UserResponse user) {
}
