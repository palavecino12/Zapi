package com.zapi.backend.payments.mercadopago;

import com.zapi.backend.shared.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Cliente HTTP de la API de Mercado Pago (Checkout Pro).
 *
 * En Node se usaba el SDK oficial (new Preference(client).create(...), new Payment(client).get(...)).
 * En Java usamos RestClient de Spring para llamar directamente a la API REST, sin agregar dependencias:
 *
 *   POST https://api.mercadopago.com/checkout/preferences   -> crear la preferencia de pago
 *   GET  https://api.mercadopago.com/v1/payments/{id}       -> consultar un pago
 *
 * Todas las peticiones llevan el header "Authorization: Bearer MP_ACCESS_TOKEN".
 * El token NUNCA se escribe en los logs.
 */
@Component
public class MercadoPagoClient {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoClient.class);
    private static final String DEFAULT_BASE_URL = "https://api.mercadopago.com";

    private final RestClient restClient;
    private final boolean configured;

    public MercadoPagoClient(AppProperties properties) {
        AppProperties.MercadoPago config = properties.mercadoPago();
        String accessToken = config == null ? null : config.accessToken();
        String baseUrl = config == null || config.baseUrl() == null || config.baseUrl().isBlank()
                ? DEFAULT_BASE_URL
                : config.baseUrl();

        this.configured = accessToken != null && !accessToken.isBlank();
        if (!configured) {
            // A diferencia de Node, no frenamos el arranque: el resto de la API funciona igual,
            // y el checkout responde un error claro hasta que se configure MP_ACCESS_TOKEN.
            log.warn("MP_ACCESS_TOKEN no está configurada: el checkout con Mercado Pago no va a funcionar");
        }

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + (configured ? accessToken : ""))
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /** Crea la preferencia de pago y devuelve su respuesta (incluye init_point). */
    public MercadoPagoDtos.PreferenceResponse createPreference(MercadoPagoDtos.PreferenceRequest request) {
        ensureConfigured();
        try {
            MercadoPagoDtos.PreferenceResponse response = restClient.post()
                    .uri("/checkout/preferences")
                    .body(request)
                    .retrieve()
                    .body(MercadoPagoDtos.PreferenceResponse.class);

            if (response == null || response.initPoint() == null) {
                throw new MercadoPagoException("Mercado Pago no devolvió la URL de pago");
            }
            return response;

        } catch (RestClientException ex) {
            log.error("Error creando la preferencia en Mercado Pago: {}", ex.getMessage());
            throw new MercadoPagoException("No se pudo generar el pago con Mercado Pago", ex);
        }
    }

    /** Consulta la información completa de un pago a partir del id que llega en el webhook. */
    public MercadoPagoDtos.PaymentInfo getPayment(String paymentId) {
        ensureConfigured();
        try {
            MercadoPagoDtos.PaymentInfo payment = restClient.get()
                    .uri("/v1/payments/{id}", paymentId)
                    .retrieve()
                    .body(MercadoPagoDtos.PaymentInfo.class);

            if (payment == null) {
                throw new MercadoPagoException("Mercado Pago no devolvió información del pago " + paymentId);
            }
            return payment;

        } catch (RestClientException ex) {
            throw new MercadoPagoException("No se pudo consultar el pago " + paymentId + " en Mercado Pago", ex);
        }
    }

    private void ensureConfigured() {
        if (!configured) {
            throw new MercadoPagoException("Mercado Pago no está configurado en el servidor (MP_ACCESS_TOKEN)");
        }
    }
}
