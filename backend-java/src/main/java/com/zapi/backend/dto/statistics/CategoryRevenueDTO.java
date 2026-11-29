package com.zapi.backend.dto.statistics;

import java.math.BigDecimal;

/**
 * Ingresos por categoría (gráfico CategoriesChart): { "category": "Bebidas", "revenue": 125000 }
 */
public record CategoryRevenueDTO(String category, BigDecimal revenue) {
}
