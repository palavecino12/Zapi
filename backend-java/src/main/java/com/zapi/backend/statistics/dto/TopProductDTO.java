package com.zapi.backend.statistics.dto;

/**
 * Producto y unidades vendidas (gráfico TopProductsChart): { "name": "Alfajor", "quantity": 32 }
 * El constructor lo usa directamente la consulta JPQL "SELECT new ...TopProductDTO(...)".
 */
public record TopProductDTO(String name, Long quantity) {
}
