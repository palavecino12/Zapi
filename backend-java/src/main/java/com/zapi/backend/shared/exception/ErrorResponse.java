package com.zapi.backend.shared.exception;

/**
 * Formato único de error de la API: { "message": "..." }.
 * Es el mismo formato que usaba el backend Node.js, y el que lee el frontend (errorResponse.message).
 */
public record ErrorResponse(String message) {
}
