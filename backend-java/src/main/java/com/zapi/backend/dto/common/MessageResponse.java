package com.zapi.backend.dto.common;

/**
 * Respuesta simple con un mensaje, por ejemplo { "message": "Producto eliminado correctamente" }.
 */
public record MessageResponse(String message) {
}
