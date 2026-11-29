package com.zapi.backend.ai;

import com.zapi.backend.ai.dto.AiInsightResponse;
import com.zapi.backend.statistics.StatisticsService;
import com.zapi.backend.statistics.dto.CategoryRevenueDTO;
import com.zapi.backend.statistics.dto.PeriodDates;
import com.zapi.backend.statistics.dto.RestockCandidateDTO;
import com.zapi.backend.statistics.dto.RevenueResponse;
import com.zapi.backend.statistics.dto.SaleStatusCountDTO;
import com.zapi.backend.statistics.dto.StatisticsPeriod;
import com.zapi.backend.statistics.dto.StockStatusDTO;
import com.zapi.backend.statistics.dto.SummaryDTO;
import com.zapi.backend.statistics.dto.TopProductDTO;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Arma el análisis de la IA sobre las estadísticas de un período.
 *
 * Las cifras se calculan SIEMPRE acá, reutilizando StatisticsService (las mismas consultas que la
 * pantalla de Estadísticas); el frontend solo manda el período. A Gemini se le envían únicamente
 * datos agregados de ventas y productos: nunca usuarios, pagos ni datos de clientes.
 */
@Service
public class AiInsightsService {

    static final String PROMPT_FILE = "prompts/statistics-insights.md";
    private static final int TOP_PRODUCTS = 10;
    private static final int RESTOCK_PRODUCTS = 10;

    private final StatisticsService statisticsService;
    private final GeminiClient geminiClient;
    private final JsonMapper jsonMapper;
    private final String systemInstruction;

    public AiInsightsService(StatisticsService statisticsService, GeminiClient geminiClient, JsonMapper jsonMapper) {
        this.statisticsService = statisticsService;
        this.geminiClient = geminiClient;
        this.jsonMapper = jsonMapper;
        this.systemInstruction = loadPrompt();
    }

    public AiInsightResponse getStatisticsInsights(StatisticsPeriod period) {
        PeriodDates dates = statisticsService.getPeriodDates(period);
        String input = buildInput(period, dates);
        String summary = geminiClient.generate(systemInstruction, input);
        return new AiInsightResponse(period.value(), dates.from().toString(), dates.to().toString(), summary);
    }

    /** Mensaje para Gemini: el período con sus fechas y el JSON de estadísticas. */
    String buildInput(StatisticsPeriod period, PeriodDates dates) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("resumen", summary(statisticsService.getSummary(period)));
        data.put("ingresosPorFecha", revenue(statisticsService.getRevenue(period)));
        data.put("productosMasVendidos", topProducts(statisticsService.getTopProducts(period, TOP_PRODUCTS)));
        data.put("ingresosPorCategoria", categories(statisticsService.getCategories(period)));
        data.put("ventasPorEstado", saleStatus(statisticsService.getSaleStatus(period)));
        data.put("inventario", stock(statisticsService.getStockOverview()));
        data.put("productosParaReponer", restock(statisticsService.getRestockCandidates(period, RESTOCK_PRODUCTS)));
        data.put("umbralStockBajo", statisticsService.getLowStockThreshold());

        return "Período: " + label(period) + " (desde " + dates.from() + " hasta " + dates.to() + ", ambas fechas incluidas)\n\n"
                + "Estadísticas del período (JSON):\n"
                + jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);
    }

    static String label(StatisticsPeriod period) {
        return switch (period) {
            case DAY -> "Hoy";
            case WEEK -> "Últimos 7 días";
            case MONTH -> "Este mes";
            case YEAR -> "Este año";
        };
    }

    private static Map<String, Object> summary(SummaryDTO summary) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("ingresosTotales", summary.totalRevenue());
        map.put("ventasPagadas", summary.totalSales());
        map.put("ticketPromedio", summary.averageTicket());
        map.put("unidadesVendidas", summary.totalUnitsSold());
        return map;
    }

    private static List<Map<String, Object>> revenue(RevenueResponse revenue) {
        return revenue.data().stream()
                .map(point -> pair("fecha", point.date(), "ingresos", point.revenue()))
                .toList();
    }

    private static List<Map<String, Object>> topProducts(List<TopProductDTO> products) {
        return products.stream()
                .map(p -> pair("producto", p.name(), "unidades", p.quantity()))
                .toList();
    }

    private static List<Map<String, Object>> categories(List<CategoryRevenueDTO> categories) {
        return categories.stream()
                .map(c -> pair("categoria", c.category(), "ingresos", c.revenue()))
                .toList();
    }

    private static Map<String, Object> saleStatus(List<SaleStatusCountDTO> statuses) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (SaleStatusCountDTO status : statuses) {
            String key = switch (status.status()) {
                case PAID -> "pagadas";
                case PENDING -> "pendientes";
                case CANCELLED -> "canceladas";
                case EXPIRED -> "expiradas";
            };
            map.put(key, status.quantity());
        }
        return map;
    }

    private static Map<String, Object> stock(List<StockStatusDTO> stock) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (StockStatusDTO status : stock) {
            String key = switch (status.status()) {
                case "AVAILABLE" -> "conStockNormal";
                case "LOW" -> "conStockBajo";
                case "OUT_OF_STOCK" -> "agotados";
                default -> status.status();
            };
            map.put(key, status.quantity());
        }
        return map;
    }

    private static List<Map<String, Object>> restock(List<RestockCandidateDTO> products) {
        return products.stream()
                .map(p -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("producto", p.name());
                    map.put("categoria", p.category());
                    map.put("stockActual", p.stock());
                    map.put("unidadesVendidasEnElPeriodo", p.unitsSoldInPeriod());
                    return map;
                })
                .toList();
    }

    /** Mapa de dos claves que conserva el orden y admite valores nulos (por ejemplo, un producto sin categoría). */
    private static Map<String, Object> pair(String k1, Object v1, String k2, Object v2) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        return map;
    }

    private static String loadPrompt() {
        try (InputStream in = new ClassPathResource(PROMPT_FILE).getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
        } catch (IOException ex) {
            throw new UncheckedIOException("No se encontró el prompt " + PROMPT_FILE, ex);
        }
    }
}
