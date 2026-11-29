package com.zapi.backend.shared.dto;

/**
 * Respuesta simple con un mensaje, por ejemplo { "message": "Producto eliminado correctamente" }.
 */
public record MessageResponse(String message) {
}
