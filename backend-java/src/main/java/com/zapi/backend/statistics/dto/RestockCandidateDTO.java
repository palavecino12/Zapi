package com.zapi.backend.statistics.dto;

/**
 * Producto activo con stock bajo o agotado, junto con lo que se vendió de él en el período.
 * Uso interno (lo consume el módulo ai para sugerir qué reponer primero); no tiene endpoint propio.
 *
 * @param name              nombre del producto
 * @param category          categoría
 * @param stock             stock actual
 * @param unitsSoldInPeriod unidades vendidas (ventas PAID) dentro del período
 */
public record RestockCandidateDTO(String name, String category, int stock, long unitsSoldInPeriod) {
}
