package com.zapi.backend.ai.dto;

/**
 * Respuesta de POST /api/ai/statistics-insights.
 *
 * @param period  período analizado (day | week | month | year)
 * @param from    primer día del período (YYYY-MM-DD, hora de Argentina)
 * @param to      último día del período (YYYY-MM-DD, inclusive)
 * @param summary texto generado por la IA: resumen breve y 2 o 3 consejos
 */
public record AiInsightResponse(String period, String from, String to, String summary) {
}
