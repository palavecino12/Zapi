package com.zapi.backend.stock.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Body de PATCH /api/products/{code}/stock  ->  { "quantity": 10 }
 */
public record AddStockRequest(
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        Integer quantity
) {
}
