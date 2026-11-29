package com.zapi.backend.statistics.dto;

import java.math.BigDecimal;

/**
 * Promedio de un día de la semana dentro de un mes (DateAnalysis -> gráfico de barras y tabla).
 * revenue se redondea a pesos enteros; sales y units a un decimal (igual que el frontend original).
 */
public record WeekdayAverageDTO(String weekday, BigDecimal revenue, double sales, double units) {
}
