package com.zapi.backend.integration.mercadopago;

/**
 * Error al comunicarse con Mercado Pago (token inválido, API caída, respuesta inesperada...).
 * El GlobalExceptionHandler la transforma en un 502 Bad Gateway.
 */
public class MercadoPagoException extends RuntimeException {

    public MercadoPagoException(String message) {
        super(message);
    }

    public MercadoPagoException(String message, Throwable cause) {
        super(message, cause);
    }
}
