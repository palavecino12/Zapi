package com.zapi.backend.controller;

import com.zapi.backend.dto.statistics.BestDaysDTO;
import com.zapi.backend.dto.statistics.CategoryRevenueDTO;
import com.zapi.backend.dto.statistics.DateRangeAnalysisDTO;
import com.zapi.backend.dto.statistics.RevenueResponse;
import com.zapi.backend.dto.statistics.SaleStatusCountDTO;
import com.zapi.backend.dto.statistics.StatisticsPeriod;
import com.zapi.backend.dto.statistics.StockStatusDTO;
import com.zapi.backend.dto.statistics.SummaryDTO;
import com.zapi.backend.dto.statistics.TopProductDTO;
import com.zapi.backend.dto.statistics.WeekdayAverageDTO;
import com.zapi.backend.service.StatisticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Endpoints de la pantalla de Estadísticas (solo ADMIN).
 * Cada endpoint alimenta un componente de frontend/src/features/statistics/components.
 *
 * period: day | week | month | year  (por defecto week)
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /** SummaryCards: ingresos, ventas, ticket promedio y unidades. */
    @GetMapping("/summary")
    public SummaryDTO summary(@RequestParam(required = false) String period) {
        return statisticsService.getSummary(StatisticsPeriod.from(period));
    }

    /** RevenueChart: evolución de ingresos. */
    @GetMapping("/revenue")
    public RevenueResponse revenue(@RequestParam(required = false) String period) {
        return statisticsService.getRevenue(StatisticsPeriod.from(period));
    }

    /** TopProductsChart: productos más vendidos (limit opcional, por defecto 5). */
    @GetMapping("/top-products")
    public List<TopProductDTO> topProducts(@RequestParam(required = false) String period,
                                           @RequestParam(required = false) Integer limit) {
        return statisticsService.getTopProducts(StatisticsPeriod.from(period), limit);
    }

    /** SaleStatusChart: cantidad de ventas por estado. */
    @GetMapping("/sale-status")
    public List<SaleStatusCountDTO> saleStatus(@RequestParam(required = false) String period) {
        return statisticsService.getSaleStatus(StatisticsPeriod.from(period));
    }

    /** StockOverview: estado actual del inventario (no depende del período). */
    @GetMapping("/stock")
    public List<StockStatusDTO> stock() {
        return statisticsService.getStockOverview();
    }

    /** CategoriesChart: ingresos por categoría. */
    @GetMapping("/categories")
    public List<CategoryRevenueDTO> categories(@RequestParam(required = false) String period) {
        return statisticsService.getCategories(StatisticsPeriod.from(period));
    }

    /** DateAnalysis (rango): totales entre dos fechas YYYY-MM-DD, ambas inclusive. */
    @GetMapping("/by-date")
    public DateRangeAnalysisDTO byDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return statisticsService.getByDateRange(from, to);
    }

    /** DateAnalysis (mensual): promedio por día de la semana. */
    @GetMapping("/weekday-average")
    public List<WeekdayAverageDTO> weekdayAverage(@RequestParam int month, @RequestParam int year) {
        return statisticsService.getWeekdayAverage(year, month);
    }

    /** DateAnalysis (mensual): mejores días del mes. */
    @GetMapping("/best-day")
    public BestDaysDTO bestDay(@RequestParam int month, @RequestParam int year) {
        return statisticsService.getBestDays(year, month);
    }
}
