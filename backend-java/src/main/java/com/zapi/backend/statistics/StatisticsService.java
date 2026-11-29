package com.zapi.backend.statistics;

import com.zapi.backend.shared.time.BusinessTime;
import com.zapi.backend.shared.config.AppProperties;
import com.zapi.backend.statistics.dto.BestDaysDTO;
import com.zapi.backend.statistics.dto.CategoryRevenueDTO;
import com.zapi.backend.statistics.dto.DailySalesDTO;
import com.zapi.backend.statistics.dto.DateRangeAnalysisDTO;
import com.zapi.backend.statistics.dto.PeriodDates;
import com.zapi.backend.statistics.dto.RestockCandidateDTO;
import com.zapi.backend.statistics.dto.RevenueResponse;
import com.zapi.backend.statistics.dto.SaleStatusCountDTO;
import com.zapi.backend.statistics.dto.StatisticsPeriod;
import com.zapi.backend.statistics.dto.StockStatusDTO;
import com.zapi.backend.statistics.dto.SummaryDTO;
import com.zapi.backend.statistics.dto.TopProductDTO;
import com.zapi.backend.statistics.dto.WeekdayAverageDTO;
import com.zapi.backend.sales.Sale;
import com.zapi.backend.sales.SaleItem;
import com.zapi.backend.sales.SaleStatus;
import com.zapi.backend.shared.exception.ApiException;
import com.zapi.backend.products.Product;
import com.zapi.backend.products.ProductRepository;
import com.zapi.backend.sales.SaleItemRepository;
import com.zapi.backend.sales.SaleRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Cálculo de las estadísticas del panel de administración (pantalla "Estadísticas").
 *
 * Reglas generales (tomadas de los comentarios de los componentes del frontend):
 *  - Los ingresos y ventas solo cuentan ventas PAID (no PENDING, CANCELLED ni EXPIRED).
 *  - Los ingresos se calculan con Sale.total y se agrupan por Sale.createdAt.
 *  - Los días se calculan en la hora de Argentina (ver BusinessTime).
 *
 * Todos los rangos son [desde, hasta): incluyen "desde" y excluyen "hasta".
 */
@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private static final String[] MONTH_LABELS =
            {"Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"};
    private static final String[] WEEKDAY_LABELS = {"lun", "mar", "mié", "jue", "vie", "sáb", "dom"};
    private static final int DEFAULT_TOP_LIMIT = 5;
    private static final int MAX_TOP_LIMIT = 20;
    private static final int MAX_RANGE_DAYS = 366;

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final ProductRepository productRepository;
    private final BusinessTime businessTime;
    private final int lowStockThreshold;

    public StatisticsService(SaleRepository saleRepository,
                             SaleItemRepository saleItemRepository,
                             ProductRepository productRepository,
                             BusinessTime businessTime,
                             AppProperties properties) {
        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.productRepository = productRepository;
        this.businessTime = businessTime;
        this.lowStockThreshold = properties.statistics() == null ? 5 : properties.statistics().lowStockThreshold();
    }

    // =====================================================================
    // 1. RESUMEN (SummaryCards) -> GET /api/statistics/summary?period=week
    // =====================================================================

    public SummaryDTO getSummary(StatisticsPeriod period) {
        DateRange range = rangeFor(period);
        List<Sale> sales = findPaidSales(range);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        long totalUnits = 0;
        for (Sale sale : sales) {
            totalRevenue = totalRevenue.add(sale.getTotal());
            totalUnits += unitsOf(sale);
        }

        long totalSales = sales.size();
        BigDecimal averageTicket = totalSales == 0
                ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(totalSales), 2, RoundingMode.HALF_UP);

        return new SummaryDTO(period.value(), totalRevenue, totalSales, averageTicket, totalUnits);
    }

    // =====================================================================
    // 2. EVOLUCIÓN DE INGRESOS (RevenueChart) -> GET /api/statistics/revenue?period=week
    // =====================================================================

    /**
     * day   -> un único punto "Hoy".
     * week  -> un punto por día de los últimos 7 días ("12 Nov").
     * month -> un punto por día del mes, hasta hoy ("1 Nov" ... "20 Nov").
     * year  -> un punto por mes, hasta el mes actual ("Ene" ... "Nov").
     * Los días/meses sin ventas aparecen con 0 para que el gráfico sea continuo.
     * Si en todo el período no hubo ventas se devuelve una lista vacía (el gráfico muestra "sin datos").
     */
    public RevenueResponse getRevenue(StatisticsPeriod period) {
        DateRange range = rangeFor(period);
        List<Sale> sales = findPaidSales(range);

        if (sales.isEmpty()) {
            return new RevenueResponse(period.value(), List.of());
        }

        // Ingresos por fecha de Argentina.
        Map<LocalDate, BigDecimal> revenueByDay = new TreeMap<>();
        for (Sale sale : sales) {
            LocalDate day = businessTime.toBusinessDate(sale.getCreatedAt());
            revenueByDay.merge(day, sale.getTotal(), BigDecimal::add);
        }

        List<RevenueResponse.Point> points = new ArrayList<>();

        switch (period) {
            case DAY -> points.add(new RevenueResponse.Point("Hoy",
                    revenueByDay.getOrDefault(range.start(), BigDecimal.ZERO)));

            case WEEK, MONTH -> {
                for (LocalDate day = range.start(); day.isBefore(range.end()); day = day.plusDays(1)) {
                    points.add(new RevenueResponse.Point(dayLabel(day),
                            revenueByDay.getOrDefault(day, BigDecimal.ZERO)));
                }
            }

            case YEAR -> {
                BigDecimal[] byMonth = new BigDecimal[12];
                revenueByDay.forEach((day, revenue) -> {
                    int index = day.getMonthValue() - 1;
                    byMonth[index] = byMonth[index] == null ? revenue : byMonth[index].add(revenue);
                });
                int currentMonth = businessTime.today().getMonthValue();
                for (int month = 1; month <= currentMonth; month++) {
                    BigDecimal value = byMonth[month - 1] == null ? BigDecimal.ZERO : byMonth[month - 1];
                    points.add(new RevenueResponse.Point(MONTH_LABELS[month - 1], value));
                }
            }
        }

        return new RevenueResponse(period.value(), points);
    }

    // =====================================================================
    // 3. PRODUCTOS MÁS VENDIDOS (TopProductsChart) -> GET /api/statistics/top-products?period=week
    // =====================================================================

    public List<TopProductDTO> getTopProducts(StatisticsPeriod period, Integer limit) {
        int size = limit == null ? DEFAULT_TOP_LIMIT : limit;
        if (size < 1 || size > MAX_TOP_LIMIT) {
            throw ApiException.badRequest("El límite debe estar entre 1 y " + MAX_TOP_LIMIT);
        }

        DateRange range = rangeFor(period);
        return saleItemRepository.findTopProducts(
                SaleStatus.PAID,
                businessTime.startOfDayUtc(range.start()),
                businessTime.startOfDayUtc(range.end()),
                PageRequest.of(0, size)
        );
    }

    // =====================================================================
    // 4. ESTADO DE LAS VENTAS (SaleStatusChart) -> GET /api/statistics/sale-status?period=week
    // =====================================================================

    /** Siempre devuelve los 4 estados (con 0 si no hubo ventas en ese estado). */
    public List<SaleStatusCountDTO> getSaleStatus(StatisticsPeriod period) {
        DateRange range = rangeFor(period);

        Map<SaleStatus, Long> counts = new EnumMap<>(SaleStatus.class);
        for (Object[] row : saleRepository.countByStatusBetween(
                businessTime.startOfDayUtc(range.start()),
                businessTime.startOfDayUtc(range.end()))) {
            counts.put((SaleStatus) row[0], ((Number) row[1]).longValue());
        }

        List<SaleStatusCountDTO> result = new ArrayList<>();
        for (SaleStatus status : SaleStatus.values()) {
            result.add(new SaleStatusCountDTO(status, counts.getOrDefault(status, 0L)));
        }
        return result;
    }

    // =====================================================================
    // 5. ESTADO DEL INVENTARIO (StockOverview) -> GET /api/statistics/stock
    // =====================================================================

    /**
     * Clasifica los productos ACTIVOS según su stock actual:
     *  OUT_OF_STOCK -> stock 0
     *  LOW          -> stock entre 1 y el umbral (zapi.statistics.low-stock-threshold, por defecto 5)
     *  AVAILABLE    -> stock mayor al umbral
     */
    public List<StockStatusDTO> getStockOverview() {
        long outOfStock = productRepository.countByIsActiveTrueAndStock(0);
        long low = productRepository.countByIsActiveTrueAndStockBetween(1, lowStockThreshold);
        long available = productRepository.countByIsActiveTrueAndStockGreaterThan(lowStockThreshold);

        return List.of(
                new StockStatusDTO("AVAILABLE", available),
                new StockStatusDTO("LOW", low),
                new StockStatusDTO("OUT_OF_STOCK", outOfStock)
        );
    }

    // =====================================================================
    // 6. INGRESOS POR CATEGORÍA (CategoriesChart) -> GET /api/statistics/categories?period=week
    // =====================================================================

    /** Suma cantidad * precio al momento de la venta, agrupado por categoría (de mayor a menor). */
    public List<CategoryRevenueDTO> getCategories(StatisticsPeriod period) {
        DateRange range = rangeFor(period);
        return saleItemRepository.findRevenueByCategory(
                SaleStatus.PAID,
                businessTime.startOfDayUtc(range.start()),
                businessTime.startOfDayUtc(range.end())
        );
    }

    // =====================================================================
    // 7. ANÁLISIS POR FECHA (DateAnalysis)
    // =====================================================================

    /**
     * Totales de un rango de fechas (ambas inclusive) -> GET /api/statistics/by-date?from=2026-11-01&to=2026-11-20
     */
    public DateRangeAnalysisDTO getByDateRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw ApiException.badRequest("La fecha 'from' no puede ser posterior a 'to'");
        }
        if (from.plusDays(MAX_RANGE_DAYS).isBefore(to)) {
            throw ApiException.badRequest("El rango de fechas no puede superar los " + MAX_RANGE_DAYS + " días");
        }

        List<DailySalesDTO> days = dailyTotals(new DateRange(from, to.plusDays(1)));

        BigDecimal revenue = BigDecimal.ZERO;
        long sales = 0;
        long units = 0;
        for (DailySalesDTO day : days) {
            revenue = revenue.add(day.revenue());
            sales += day.sales();
            units += day.units();
        }

        return new DateRangeAnalysisDTO(from.toString(), to.toString(), revenue, sales, units, days);
    }

    /**
     * Promedio por día de la semana de un mes -> GET /api/statistics/weekday-average?month=11&year=2026
     *
     * Ejemplo: el promedio de los "lunes" es la suma de lo vendido todos los lunes del mes dividida
     * por la cantidad de lunes. Los días sin ventas cuentan como 0. Si el mes es el actual, solo se
     * consideran los días hasta hoy (los días futuros todavía no ocurrieron).
     * Si el mes no tuvo ventas se devuelve una lista vacía.
     */
    public List<WeekdayAverageDTO> getWeekdayAverage(int year, int month) {
        DateRange monthRange = monthRange(year, month);
        if (monthRange == null) {
            return List.of();
        }

        List<DailySalesDTO> days = dailyTotals(monthRange);
        if (days.isEmpty()) {
            return List.of();
        }

        Map<LocalDate, DailySalesDTO> byDate = new TreeMap<>();
        days.forEach(day -> byDate.put(LocalDate.parse(day.date()), day));

        BigDecimal[] revenue = new BigDecimal[7];
        long[] sales = new long[7];
        long[] units = new long[7];
        int[] dayCount = new int[7];

        for (LocalDate day = monthRange.start(); day.isBefore(monthRange.end()); day = day.plusDays(1)) {
            int index = day.getDayOfWeek().getValue() - 1; // lunes = 0 ... domingo = 6
            DailySalesDTO record = byDate.get(day);

            revenue[index] = (revenue[index] == null ? BigDecimal.ZERO : revenue[index])
                    .add(record == null ? BigDecimal.ZERO : record.revenue());
            sales[index] += record == null ? 0 : record.sales();
            units[index] += record == null ? 0 : record.units();
            dayCount[index]++;
        }

        List<WeekdayAverageDTO> result = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            int count = dayCount[i];
            BigDecimal avgRevenue = count == 0
                    ? BigDecimal.ZERO
                    : revenue[i].divide(BigDecimal.valueOf(count), 0, RoundingMode.HALF_UP);
            double avgSales = count == 0 ? 0 : roundOneDecimal((double) sales[i] / count);
            double avgUnits = count == 0 ? 0 : roundOneDecimal((double) units[i] / count);

            result.add(new WeekdayAverageDTO(WEEKDAY_LABELS[i], avgRevenue, avgSales, avgUnits));
        }
        return result;
    }

    /**
     * Mejor día del mes según ingresos, cantidad de ventas y unidades -> GET /api/statistics/best-day?month=11&year=2026
     * Ante un empate gana el día más antiguo.
     */
    public BestDaysDTO getBestDays(int year, int month) {
        DateRange monthRange = monthRange(year, month);
        if (monthRange == null) {
            return new BestDaysDTO(null, null, null);
        }

        List<DailySalesDTO> days = dailyTotals(monthRange);
        if (days.isEmpty()) {
            return new BestDaysDTO(null, null, null);
        }

        DailySalesDTO bestRevenue = days.get(0);
        DailySalesDTO bestSales = days.get(0);
        DailySalesDTO bestUnits = days.get(0);

        for (DailySalesDTO day : days) {
            if (day.revenue().compareTo(bestRevenue.revenue()) > 0) bestRevenue = day;
            if (day.sales() > bestSales.sales()) bestSales = day;
            if (day.units() > bestUnits.units()) bestUnits = day;
        }

        return new BestDaysDTO(bestRevenue, bestSales, bestUnits);
    }

    // =====================================================================
    // 8. DATOS DE USO INTERNO (módulo ai). No cambian ningún endpoint existente.
    // =====================================================================

    /** Fechas que abarca el período (ambas inclusive), para mostrarlas junto al análisis. */
    public PeriodDates getPeriodDates(StatisticsPeriod period) {
        DateRange range = rangeFor(period);
        return new PeriodDates(range.start(), range.end().minusDays(1));
    }

    /** Umbral de "stock bajo" configurado (LOW_STOCK_THRESHOLD). */
    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    /**
     * Productos activos con stock bajo o agotado (stock menor o igual al umbral), con las unidades
     * vendidas de cada uno en el período. Ordenados por lo más urgente de reponer: más vendidos primero
     * y, ante un empate, el de menor stock. Se devuelven como máximo "limit" productos.
     */
    public List<RestockCandidateDTO> getRestockCandidates(StatisticsPeriod period, int limit) {
        List<Product> lowStock = productRepository.findByIsActiveTrueAndStockLessThanEqual(lowStockThreshold);
        if (lowStock.isEmpty()) {
            return List.of();
        }

        DateRange range = rangeFor(period);
        Map<Integer, Long> unitsByProduct = new HashMap<>();
        for (Object[] row : saleItemRepository.sumUnitsByProduct(
                SaleStatus.PAID,
                businessTime.startOfDayUtc(range.start()),
                businessTime.startOfDayUtc(range.end()),
                lowStock.stream().map(Product::getId).toList())) {
            unitsByProduct.put((Integer) row[0], ((Number) row[1]).longValue());
        }

        return lowStock.stream()
                .map(product -> new RestockCandidateDTO(
                        product.getName(),
                        product.getCategory(),
                        product.getStock(),
                        unitsByProduct.getOrDefault(product.getId(), 0L)))
                .sorted(Comparator.comparingLong(RestockCandidateDTO::unitsSoldInPeriod).reversed()
                        .thenComparingInt(RestockCandidateDTO::stock)
                        .thenComparing(RestockCandidateDTO::name))
                .limit(limit)
                .toList();
    }

    // =====================================================================
    // MÉTODOS AUXILIARES
    // =====================================================================

    /** Rango de fechas de Argentina [start, end) para cada período del filtro. */
    DateRange rangeFor(StatisticsPeriod period) {
        LocalDate today = businessTime.today();
        LocalDate tomorrow = today.plusDays(1);

        return switch (period) {
            case DAY -> new DateRange(today, tomorrow);
            case WEEK -> new DateRange(today.minusDays(6), tomorrow);
            case MONTH -> new DateRange(today.withDayOfMonth(1), tomorrow);
            case YEAR -> new DateRange(today.withDayOfYear(1), tomorrow);
        };
    }

    /**
     * Días de un mes que ya ocurrieron: del 1 al último día del mes, o hasta hoy si es el mes actual.
     * Devuelve null si el mes está completamente en el futuro.
     */
    private DateRange monthRange(int year, int month) {
        if (month < 1 || month > 12) {
            throw ApiException.badRequest("El mes debe estar entre 1 y 12");
        }
        if (year < 2000 || year > 2100) {
            throw ApiException.badRequest("El año no es válido");
        }

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate tomorrow = businessTime.today().plusDays(1);
        LocalDate end = yearMonth.atEndOfMonth().plusDays(1);
        if (end.isAfter(tomorrow)) {
            end = tomorrow;
        }

        return start.isBefore(end) ? new DateRange(start, end) : null;
    }

    /** Ventas pagadas cuyo createdAt cae dentro del rango (convertido a UTC para consultar la base). */
    private List<Sale> findPaidSales(DateRange range) {
        return saleRepository.findWithItemsByStatusBetween(
                SaleStatus.PAID,
                businessTime.startOfDayUtc(range.start()),
                businessTime.startOfDayUtc(range.end())
        );
    }

    /** Totales por día (solo los días con ventas), ordenados por fecha. */
    private List<DailySalesDTO> dailyTotals(DateRange range) {
        Map<LocalDate, BigDecimal> revenue = new TreeMap<>();
        Map<LocalDate, Long> sales = new TreeMap<>();
        Map<LocalDate, Long> units = new TreeMap<>();

        for (Sale sale : findPaidSales(range)) {
            LocalDate day = businessTime.toBusinessDate(sale.getCreatedAt());
            revenue.merge(day, sale.getTotal(), BigDecimal::add);
            sales.merge(day, 1L, Long::sum);
            units.merge(day, unitsOf(sale), Long::sum);
        }

        return revenue.keySet().stream()
                .map(day -> new DailySalesDTO(day.toString(), revenue.get(day), sales.get(day), units.get(day)))
                .toList();
    }

    private static long unitsOf(Sale sale) {
        return sale.getItems().stream().mapToLong(SaleItem::getQuantity).sum();
    }

    private static String dayLabel(LocalDate day) {
        return day.getDayOfMonth() + " " + MONTH_LABELS[day.getMonthValue() - 1];
    }

    private static double roundOneDecimal(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    /** Rango de fechas de Argentina: incluye start y excluye end. */
    record DateRange(LocalDate start, LocalDate end) {
    }
}
