package com.zapi.backend.ai;

import com.google.genai.errors.ClientException;
import com.google.genai.errors.GenAiIOException;
import com.google.genai.errors.ServerException;
import com.zapi.backend.shared.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Manejo de errores del cliente de Gemini, sin red: se prueban la falta de configuración,
 * la respuesta vacía y la traducción de los errores del SDK.
 */
class GeminiClientTest {

    @Test
    void sinApiKeyResponde503SinLlamarAGemini() {
        GeminiClient client = new GeminiClient(new AiProperties("  ", null, null, null));

        assertThatThrownBy(() -> client.generate("instrucciones", "datos"))
                .isInstanceOf(ApiException.class)
                .hasMessage(GeminiClient.NOT_CONFIGURED)
                .extracting(ex -> ((ApiException) ex).getStatus())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void respuestaVaciaEsError502() {
        for (String empty : new String[]{null, "", "   \n "}) {
            assertThatThrownBy(() -> GeminiClient.requireText(empty))
                    .isInstanceOf(ApiException.class)
                    .hasMessage(GeminiClient.EMPTY_RESPONSE);
        }
        assertThat(GeminiClient.requireText("  Resumen.  \n")).isEqualTo("Resumen.");
    }

    @Test
    void limiteDeUso429() {
        expect(new ClientException(429, "RESOURCE_EXHAUSTED", "Quota exceeded"),
                HttpStatus.TOO_MANY_REQUESTS, GeminiClient.RATE_LIMITED);
    }

    @Test
    void timeout() {
        expect(new GenAiIOException("Failed to execute HTTP request", new SocketTimeoutException("timeout")),
                HttpStatus.GATEWAY_TIMEOUT, GeminiClient.TIMEOUT);
        expect(new RuntimeException(new HttpTimeoutException("request timed out")),
                HttpStatus.GATEWAY_TIMEOUT, GeminiClient.TIMEOUT);
        expect(new ServerException(504, "DEADLINE_EXCEEDED", "Deadline exceeded"),
                HttpStatus.GATEWAY_TIMEOUT, GeminiClient.TIMEOUT);
    }

    @Test
    void keyOModeloInvalidos() {
        expect(new ClientException(400, "INVALID_ARGUMENT", "API key not valid"),
                HttpStatus.BAD_GATEWAY, GeminiClient.INVALID_CONFIG);
        expect(new ClientException(404, "NOT_FOUND", "model not found"),
                HttpStatus.BAD_GATEWAY, GeminiClient.INVALID_CONFIG);
    }

    @Test
    void otrosErrores() {
        expect(new ServerException(503, "UNAVAILABLE", "overloaded"),
                HttpStatus.BAD_GATEWAY, GeminiClient.UNAVAILABLE);
        expect(new IllegalStateException("algo raro"),
                HttpStatus.BAD_GATEWAY, GeminiClient.UNAVAILABLE);
    }

    private static void expect(Throwable sdkError, HttpStatus status, String message) {
        ApiException ex = GeminiClient.translate(sdkError);
        assertThat(ex.getStatus()).isEqualTo(status);
        assertThat(ex.getMessage()).isEqualTo(message);
    }
}
