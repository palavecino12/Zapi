package com.zapi.backend.statistics.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Análisis por rango de fechas (DateAnalysis -> "Análisis por rango de fechas").
 * Totales del rango + el detalle de los días que tuvieron ventas.
 */
public record DateRangeAnalysisDTO(
        String from,
        String to,
        BigDecimal revenue,
        long sales,
        long units,
        List<DailySalesDTO> days
) {
}
