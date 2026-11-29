package com.zapi.backend.statistics.dto;

import com.zapi.backend.sales.SaleStatus;

/**
 * Cantidad de ventas en un estado (gráfico SaleStatusChart): { "status": "PAID", "quantity": 120 }
 */
public record SaleStatusCountDTO(SaleStatus status, long quantity) {
}
