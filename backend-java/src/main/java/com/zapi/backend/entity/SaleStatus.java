package com.zapi.backend.entity;

/**
 * Estados posibles de una venta (mismo ENUM que la columna `Sale.status` en MySQL).
 *
 * PENDING   -> se creó la venta y el cliente fue enviado a Mercado Pago.
 * PAID      -> Mercado Pago confirmó el pago (lo marca el webhook).
 * CANCELLED -> reservado para ventas canceladas.
 * EXPIRED   -> reservado para ventas que nunca se pagaron.
 */
public enum SaleStatus {
    PENDING,
    PAID,
    CANCELLED,
    EXPIRED
}
