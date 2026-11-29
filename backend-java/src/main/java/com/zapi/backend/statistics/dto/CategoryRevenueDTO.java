package com.zapi.backend.statistics.dto;

import java.math.BigDecimal;

/**
 * Ingresos por categoría (gráfico CategoriesChart): { "category": "Bebidas", "revenue": 125000 }
 */
public record CategoryRevenueDTO(String category, BigDecimal revenue) {
}
