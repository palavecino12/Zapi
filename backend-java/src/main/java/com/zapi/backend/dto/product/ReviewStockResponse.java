package com.zapi.backend.dto.product;

import java.util.List;

/**
 * Resultado de la revisión de stock físico.
 * status: "correct" (coincide), "missing" (falta mercadería) o "surplus" (sobra mercadería).
 */
public record ReviewStockResponse(String message, List<Result> results) {

    public record Result(
            ProductSummary product,
            int databaseStock,
            int physicalStock,
            int difference,
            String status
    ) {
    }

    public record ProductSummary(String code, String name) {
    }
}
