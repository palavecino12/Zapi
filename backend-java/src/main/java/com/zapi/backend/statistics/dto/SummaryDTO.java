package com.zapi.backend.statistics.dto;

import java.math.BigDecimal;

/**
 * Indicadores principales (tarjetas SummaryCards).
 *
 * totalRevenue   = suma de Sale.total de las ventas PAID del período.
 * totalSales     = cantidad de ventas PAID.
 * averageTicket  = totalRevenue / totalSales (0 si no hay ventas).
 * totalUnitsSold = suma de SaleItem.quantity de esas ventas.
 */
public record SummaryDTO(
        String period,
        BigDecimal totalRevenue,
        long totalSales,
        BigDecimal averageTicket,
        long totalUnitsSold
) {
}
