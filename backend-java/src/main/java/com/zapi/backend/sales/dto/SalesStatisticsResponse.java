package com.zapi.backend.sales.dto;

import com.zapi.backend.statistics.dto.TopProductDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * Estadísticas generales heredadas del backend Node.js (GET /api/sales/statistics).
 * Se mantienen por compatibilidad; el panel nuevo usa los endpoints /api/statistics/*.
 */
public record SalesStatisticsResponse(
        long totalSales,
        BigDecimal totalRevenue,
        List<DayRevenue> revenueByDay,
        List<TopProductDTO> topProducts
) {

    public record DayRevenue(String date, BigDecimal total) {
    }
}
