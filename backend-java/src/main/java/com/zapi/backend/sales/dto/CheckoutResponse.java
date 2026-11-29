package com.zapi.backend.sales.dto;

/**
 * URL de Mercado Pago (init_point) a la que el frontend redirige al cliente para pagar.
 */
public record CheckoutResponse(String url) {
}
