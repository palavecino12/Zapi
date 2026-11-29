package com.zapi.backend.products.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Body de POST /api/products. Igual que en Node, los datos vienen dentro de "product":
 * { "product": { "code": "779...", "name": "Alfajor", "price": 900, "stock": 20, "category": "Golosinas" } }
 *
 * @Valid sobre "product" hace que también se validen los campos internos.
 */
public record CreateProductRequest(
        @NotNull(message = "Los datos del producto son obligatorios")
        @Valid
        ProductData product
) {

    public record ProductData(
            @NotBlank(message = "El código es obligatorio")
            String code,

            @NotBlank(message = "El nombre es obligatorio")
            String name,

            @NotNull(message = "El precio es obligatorio")
            @Positive(message = "El precio debe ser mayor a 0")
            BigDecimal price,

            @NotNull(message = "El stock es obligatorio")
            @PositiveOrZero(message = "El stock no puede ser negativo")
            Integer stock,

            @NotBlank(message = "La categoría es obligatoria")
            String category
    ) {
    }
}
