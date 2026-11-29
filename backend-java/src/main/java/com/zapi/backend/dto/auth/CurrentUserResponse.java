package com.zapi.backend.dto.auth;

/**
 * Respuesta de GET /api/auth/me: { "user": { "id": 1, "username": "admin", "role": "ADMIN" } }
 */
public record CurrentUserResponse(UserResponse user) {
}
