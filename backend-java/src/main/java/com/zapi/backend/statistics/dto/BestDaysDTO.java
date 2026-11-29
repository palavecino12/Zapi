package com.zapi.backend.statistics.dto;

/**
 * Mejores días de un mes según cada métrica (DateAnalysis -> tarjetas "Mejores días").
 * Los tres campos son null si el mes no tuvo ventas.
 */
public record BestDaysDTO(DailySalesDTO revenue, DailySalesDTO sales, DailySalesDTO units) {
}
