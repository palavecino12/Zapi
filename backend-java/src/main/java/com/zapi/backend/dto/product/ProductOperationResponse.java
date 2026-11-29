package com.zapi.backend.dto.product;

/**
 * Respuesta de las operaciones que modifican un producto:
 * { "message": "Producto creado con éxito", "product": { ... } }
 */
public record ProductOperationResponse(String message, ProductResponse product) {
}
