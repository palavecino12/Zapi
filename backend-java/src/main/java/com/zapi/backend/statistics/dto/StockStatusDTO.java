package com.zapi.backend.statistics.dto;

/**
 * Cantidad de productos en cada situación de stock (gráfico StockOverview).
 * status: AVAILABLE (stock normal), LOW (stock bajo) u OUT_OF_STOCK (agotado).
 */
public record StockStatusDTO(String status, long quantity) {
}
