package com.zapi.backend.statistics.dto;

import java.time.LocalDate;

/**
 * Fechas (hora de Argentina) que abarca un período del filtro. Ambas inclusive.
 * Ejemplo para "week" con hoy = 20/11/2026: from = 2026-11-14, to = 2026-11-20.
 */
public record PeriodDates(LocalDate from, LocalDate to) {
}
