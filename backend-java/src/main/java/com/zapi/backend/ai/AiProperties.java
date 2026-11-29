package com.zapi.backend.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración de Gemini (prefijo "zapi.ai" en application.properties).
 *
 * @param apiKey          clave de la API de Gemini. Sale SOLO de la variable de entorno GEMINI_API_KEY.
 * @param model           modelo a usar (GEMINI_MODEL). Por defecto gemini-3.5-flash-lite.
 * @param timeoutSeconds  tiempo máximo de espera de la respuesta (GEMINI_TIMEOUT_SECONDS).
 * @param maxOutputTokens límite de tokens de la respuesta (mantiene el texto corto y acota el costo).
 */
@ConfigurationProperties(prefix = "zapi.ai")
public record AiProperties(String apiKey, String model, Integer timeoutSeconds, Integer maxOutputTokens) {

    public static final String DEFAULT_MODEL = "gemini-3.5-flash-lite";

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String modelOrDefault() {
        return model == null || model.isBlank() ? DEFAULT_MODEL : model.trim();
    }

    public int timeoutSecondsOrDefault() {
        return timeoutSeconds == null || timeoutSeconds <= 0 ? 30 : timeoutSeconds;
    }

    public int maxOutputTokensOrDefault() {
        return maxOutputTokens == null || maxOutputTokens <= 0 ? 1024 : maxOutputTokens;
    }
}
