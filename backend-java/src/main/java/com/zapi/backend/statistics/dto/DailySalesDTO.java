package com.zapi.backend.statistics.dto;

import java.math.BigDecimal;

/**
 * Totales de un día (fecha de Argentina en formato YYYY-MM-DD).
 * { "date": "2026-11-15", "revenue": 40200, "sales": 24, "units": 53 }
 */
public record DailySalesDTO(String date, BigDecimal revenue, long sales, long units) {
}
