package com.zapi.backend.dto.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Body de POST /api/products/review-stock (conteo de stock físico):
 * { "products": [ { "code": "779...", "physicalStock": 12 }, ... ] }
 */
public record ReviewStockRequest(
        @NotNull(message = "Debes enviar al menos un producto")
        @NotEmpty(message = "Debes enviar al menos un producto")
        List<@NotNull(message = "El producto es obligatorio") @Valid Item> products
) {

    public record Item(
            @NotBlank(message = "El código del producto es obligatorio")
            String code,

            @NotNull(message = "El stock físico es obligatorio")
            @Min(value = 0, message = "El stock no puede ser negativo")
            Integer physicalStock
    ) {
    }
}
