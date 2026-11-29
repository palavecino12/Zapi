package com.zapi.backend.shared.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.ZoneId;
import java.util.List;

/**
 * Propiedades propias de Zapi (prefijo "zapi" en application.properties).
 *
 * @ConfigurationProperties "vuelca" las propiedades zapi.* en este objeto tipado.
 * Así en el resto del código inyectamos AppProperties en vez de leer variables sueltas.
 *
 * @param frontendUrl  URL del frontend (back_urls de Mercado Pago). Variable FRONTEND_URL.
 * @param backendUrl   URL pública del backend (notification_url del webhook). Variable BACKEND_URL.
 * @param timezone     Zona horaria del negocio para agrupar ventas por día.
 * @param cors         Orígenes permitidos para CORS.
 * @param jwt          Configuración del token JWT.
 * @param mercadoPago  Configuración de Mercado Pago.
 * @param statistics   Parámetros de las estadísticas.
 */
@ConfigurationProperties(prefix = "zapi")
public record AppProperties(
        String frontendUrl,
        String backendUrl,
        String timezone,
        Cors cors,
        Jwt jwt,
        MercadoPago mercadoPago,
        Statistics statistics
) {

    /** @param allowedOrigins orígenes separados por coma (por ejemplo http://localhost:5173). */
    public record Cors(List<String> allowedOrigins) {
    }

    /**
     * @param secret    clave para firmar el JWT (JWT_SECRET). Mínimo 32 caracteres.
     * @param expiresIn duración del token con el mismo formato que Node: "8h", "30m", "1d" o segundos.
     */
    public record Jwt(String secret, String expiresIn) {
    }

    /**
     * @param accessToken token de Mercado Pago (MP_ACCESS_TOKEN). Usar el de PRUEBA en desarrollo.
     * @param baseUrl     URL de la API de Mercado Pago.
     */
    public record MercadoPago(String accessToken, String baseUrl) {
    }

    /** @param lowStockThreshold un producto con stock entre 1 y este valor se considera "stock bajo". */
    public record Statistics(int lowStockThreshold) {
    }

    public ZoneId zoneId() {
        return ZoneId.of(timezone == null || timezone.isBlank() ? "America/Argentina/Mendoza" : timezone);
    }
}
