package com.zapi.backend.ai;

import com.google.genai.Client;
import com.google.genai.gaos.models.interactions.CreateModelInteraction;
import com.google.genai.gaos.models.interactions.GenerationConfig;
import com.google.genai.gaos.models.interactions.Interaction;
import com.google.genai.gaos.models.interactions.InteractionsInput;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;
import com.google.genai.gaos.models.operations.CreateInteractionResponse;
import com.google.genai.gaos.utils.RetryConfig;
import com.zapi.backend.shared.exception.ApiException;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.InterruptedIOException;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.TimeoutException;

/**
 * Única puerta de salida hacia Gemini (SDK oficial com.google.genai:google-genai).
 *
 * Hace UNA sola llamada a la Interactions API, igual que el bot de referencia en Python:
 *   client.interactions.create(model=..., input=..., system_instruction=..., store=False)
 * Sin herramientas, sin historial (store=false: Google no guarda la interacción) y sin reintentos
 * automáticos, para que un 429 se informe enseguida en vez de dejar la pantalla esperando.
 *
 * Todos los errores se traducen a ApiException con un mensaje claro para el administrador.
 * La API key nunca se escribe en los logs ni en las respuestas.
 */
@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    static final String NOT_CONFIGURED =
            "La consulta a la IA no está disponible: falta configurar GEMINI_API_KEY en el servidor.";
    static final String RATE_LIMITED =
            "Se alcanzó el límite de uso de la IA. Esperá unos minutos y volvé a intentar.";
    static final String TIMEOUT =
            "La IA tardó demasiado en responder. Probá de nuevo en unos segundos.";
    static final String EMPTY_RESPONSE =
            "La IA no devolvió ninguna respuesta. Probá de nuevo.";
    static final String INVALID_CONFIG =
            "Gemini rechazó la consulta: revisá que GEMINI_API_KEY y GEMINI_MODEL sean válidos.";
    static final String UNAVAILABLE =
            "No se pudo consultar a la IA en este momento. Probá de nuevo más tarde.";

    private final AiProperties properties;
    private volatile Client client;

    public GeminiClient(AiProperties properties) {
        this.properties = properties;
    }

    /**
     * Envía las instrucciones (system instruction) y los datos, y devuelve el texto generado.
     *
     * @throws ApiException 503 sin configuración, 429 límite de uso, 504 timeout, 502 respuesta vacía u otro error
     */
    public String generate(String systemInstruction, String input) {
        if (!properties.isConfigured()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, NOT_CONFIGURED);
        }

        CreateModelInteraction params = CreateModelInteraction.builder()
                .model(properties.modelOrDefault())
                .input(InteractionsInput.of(input))
                .systemInstruction(systemInstruction)
                .store(false)
                .generationConfig(GenerationConfig.builder()
                        .maxOutputTokens(properties.maxOutputTokensOrDefault())
                        .build())
                .build();

        String text;
        try {
            CreateInteractionResponse response = client().interactions.create()
                    .body(CreateInteractionRequestBody.of(params))
                    .timeout(Duration.ofSeconds(properties.timeoutSecondsOrDefault()))
                    .retryConfig(RetryConfig.noRetries())
                    .call();
            text = response.interaction().flatMap(Interaction::outputText).orElse(null);
        } catch (RuntimeException ex) {
            throw translate(ex);
        }

        return requireText(text);
    }

    /** Devuelve el texto sin espacios sobrantes, o un error 502 si vino vacío. */
    static String requireText(String text) {
        if (text == null || text.isBlank()) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, EMPTY_RESPONSE);
        }
        return text.strip();
    }

    /** Convierte un error del SDK (o de red) en un ApiException con un mensaje entendible. */
    static ApiException translate(Throwable ex) {
        if (ex instanceof ApiException apiException) {
            return apiException;
        }

        if (isTimeout(ex)) {
            log.warn("Gemini no respondió a tiempo: {}", ex.toString());
            return new ApiException(HttpStatus.GATEWAY_TIMEOUT, TIMEOUT);
        }

        if (ex instanceof com.google.genai.errors.ApiException sdkError) {
            int code = sdkError.code();
            log.warn("Gemini respondió con error HTTP {}: {}", code, sdkError.message());
            if (code == 429) {
                return new ApiException(HttpStatus.TOO_MANY_REQUESTS, RATE_LIMITED);
            }
            if (code == 408 || code == 504) {
                return new ApiException(HttpStatus.GATEWAY_TIMEOUT, TIMEOUT);
            }
            if (code == 400 || code == 401 || code == 403 || code == 404) {
                return new ApiException(HttpStatus.BAD_GATEWAY, INVALID_CONFIG);
            }
            return new ApiException(HttpStatus.BAD_GATEWAY, UNAVAILABLE);
        }

        log.warn("Error inesperado al consultar Gemini: {}", ex.toString());
        return new ApiException(HttpStatus.BAD_GATEWAY, UNAVAILABLE);
    }

    private static boolean isTimeout(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause() == t ? null : t.getCause()) {
            if (t instanceof HttpTimeoutException || t instanceof SocketTimeoutException
                    || t instanceof TimeoutException || t instanceof InterruptedIOException) {
                return true;
            }
            String message = t.getMessage();
            if (message != null && message.toLowerCase(Locale.ROOT).contains("timed out")) {
                return true;
            }
        }
        return false;
    }

    /** El cliente se crea recién en la primera consulta: sin API key la aplicación arranca igual. */
    private Client client() {
        Client current = client;
        if (current == null) {
            synchronized (this) {
                current = client;
                if (current == null) {
                    current = Client.builder().apiKey(properties.apiKey().trim()).build();
                    client = current;
                }
            }
        }
        return current;
    }

    @PreDestroy
    void close() {
        Client current = client;
        if (current != null) {
            try {
                current.close();
            } catch (Exception ex) {
                log.debug("No se pudo cerrar el cliente de Gemini: {}", ex.toString());
            }
        }
    }
}
