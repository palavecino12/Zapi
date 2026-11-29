package com.zapi.backend.ai;

import com.zapi.backend.ai.dto.AiInsightResponse;
import com.zapi.backend.statistics.dto.StatisticsPeriod;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints del módulo de IA (solo ADMIN, por la misma regla "/api/**" que protege las estadísticas).
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiInsightsService aiInsightsService;

    public AiController(AiInsightsService aiInsightsService) {
        this.aiInsightsService = aiInsightsService;
    }

    /**
     * Botón "Consultar a la IA" de la pantalla de Estadísticas.
     * Recibe el mismo filtro que las estadísticas (?period=day|week|month|year, por defecto week).
     * Es POST porque cada llamada consulta a un servicio externo con costo: no se debe cachear ni repetir sola.
     */
    @PostMapping("/statistics-insights")
    public AiInsightResponse statisticsInsights(@RequestParam(required = false) String period) {
        return aiInsightsService.getStatisticsInsights(StatisticsPeriod.from(period));
    }
}
