package com.zapi.backend.dto.statistics;

import com.zapi.backend.entity.SaleStatus;

/**
 * Cantidad de ventas en un estado (gráfico SaleStatusChart): { "status": "PAID", "quantity": 120 }
 */
public record SaleStatusCountDTO(SaleStatus status, long quantity) {
}
