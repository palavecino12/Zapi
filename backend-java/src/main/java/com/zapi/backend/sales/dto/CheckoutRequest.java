package com.zapi.backend.sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * Body de POST /api/sales/checkout:
 * { "cart": [ { "productId": 1, "quantity": 2 }, { "productId": 5, "quantity": 1 } ] }
 */
public record CheckoutRequest(
        @NotNull(message = "El carrito no puede estar vacío")
        @NotEmpty(message = "El carrito no puede estar vacío")
        List<@NotNull(message = "El producto del carrito es obligatorio") @Valid CartItem> cart
) {

    public record CartItem(
            @NotNull(message = "El id del producto es obligatorio")
            @Positive(message = "El id del producto debe ser un número positivo")
            Integer productId,

            @NotNull(message = "La cantidad es obligatoria")
            @Positive(message = "La cantidad debe ser mayor a 0")
            Integer quantity
    ) {
    }
}
