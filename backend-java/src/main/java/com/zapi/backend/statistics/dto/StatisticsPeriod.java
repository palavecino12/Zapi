package com.zapi.backend.statistics.dto;

import com.zapi.backend.shared.exception.ApiException;

/**
 * Períodos del filtro de estadísticas (componente PeriodFilter del frontend).
 *
 * day   -> hoy
 * week  -> últimos 7 días (incluye hoy)
 * month -> mes actual
 * year  -> año actual
 */
public enum StatisticsPeriod {
    DAY, WEEK, MONTH, YEAR;

    /** Convierte el texto del query param (?period=week) en el enum. Por defecto: WEEK. */
    public static StatisticsPeriod from(String value) {
        if (value == null || value.isBlank()) {
            return WEEK;
        }
        return switch (value.trim().toLowerCase()) {
            case "day" -> DAY;
            case "week" -> WEEK;
            case "month" -> MONTH;
            case "year" -> YEAR;
            default -> throw ApiException.badRequest("El período debe ser day, week, month o year");
        };
    }

    /** Valor en minúsculas, tal como lo usa el frontend. */
    public String value() {
        return name().toLowerCase();
    }
}
