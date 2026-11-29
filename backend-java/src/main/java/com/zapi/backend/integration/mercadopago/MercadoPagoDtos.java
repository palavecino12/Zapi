package com.zapi.backend.integration.mercadopago;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * Objetos que intercambiamos con la API REST de Mercado Pago.
 *
 * Mercado Pago usa nombres en snake_case (unit_price, init_point...). Con @JsonProperty
 * indicamos el nombre exacto del campo en el JSON, manteniendo camelCase en Java.
 * @JsonIgnoreProperties(ignoreUnknown = true): Mercado Pago devuelve MUCHOS campos;
 * solo leemos los que necesitamos y el resto se ignora.
 */
public final class MercadoPagoDtos {

    private MercadoPagoDtos() {
    }

    /** Body de POST /checkout/preferences (crear la "preferencia" de pago de Checkout Pro). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PreferenceRequest(
            List<Item> items,
            @JsonProperty("external_reference") String externalReference,
            @JsonProperty("back_urls") BackUrls backUrls,
            @JsonProperty("auto_return") String autoReturn,
            @JsonProperty("notification_url") String notificationUrl
    ) {
    }

    /** Un producto dentro de la preferencia. */
    public record Item(
            String id,
            String title,
            Integer quantity,
            @JsonProperty("unit_price") BigDecimal unitPrice,
            @JsonProperty("currency_id") String currencyId
    ) {
    }

    /** URLs del frontend a las que Mercado Pago devuelve al cliente después de pagar. */
    public record BackUrls(String success, String failure, String pending) {
    }

    /** Respuesta de la preferencia: init_point es la URL de pago a la que se redirige al cliente. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PreferenceResponse(
            String id,
            @JsonProperty("init_point") String initPoint,
            @JsonProperty("sandbox_init_point") String sandboxInitPoint
    ) {
    }

    /** Información de un pago (GET /v1/payments/{id}). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PaymentInfo(
            Long id,
            String status,
            @JsonProperty("external_reference") String externalReference,
            @JsonProperty("transaction_amount") BigDecimal transactionAmount,
            @JsonProperty("payment_method_id") String paymentMethodId
    ) {
    }
}
