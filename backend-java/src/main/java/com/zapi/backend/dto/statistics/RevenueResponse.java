package com.zapi.backend.dto.statistics;

import java.math.BigDecimal;
import java.util.List;

/**
 * Evolución de ingresos (gráfico RevenueChart).
 * { "period": "week", "data": [ { "date": "12 Nov", "revenue": 28000 }, ... ] }
 */
public record RevenueResponse(String period, List<Point> data) {

    public record Point(String date, BigDecimal revenue) {
    }
}
