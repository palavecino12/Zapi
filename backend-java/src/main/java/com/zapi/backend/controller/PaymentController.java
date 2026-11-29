package com.zapi.backend.controller;

import com.zapi.backend.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Recibe las notificaciones (webhooks) de Mercado Pago.
 *
 * Mercado Pago envía, por ejemplo:  { "type": "payment", "data": { "id": "123456789" } }
 *
 * SIEMPRE respondemos 200: si respondiéramos un error, Mercado Pago reintentaría la notificación
 * muchas veces. Los errores se registran en el log para investigarlos.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** POST /api/payments/webhook (pública, la llama Mercado Pago). */
    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@RequestBody(required = false) Map<String, Object> body,
                                        @RequestParam(name = "data.id", required = false) String queryPaymentId) {

        // Si la notificación es de otro tipo (por ejemplo "merchant_order"), no nos interesa.
        Object type = body == null ? null : body.get("type");
        if (type != null && !"payment".equals(type.toString())) {
            return ResponseEntity.ok().build();
        }

        String paymentId = extractPaymentId(body, queryPaymentId);
        if (paymentId == null) {
            return ResponseEntity.ok().build();
        }

        try {
            paymentService.processPayment(paymentId);
        } catch (Exception ex) {
            // Registramos el error pero no se lo devolvemos a Mercado Pago.
            log.error("Error procesando el pago {}: {}", paymentId, ex.getMessage());
        }

        // Respondemos 200 para indicar que la notificación fue recibida.
        return ResponseEntity.ok().build();
    }

    /** Lee body.data.id (o el query param data.id que Mercado Pago también envía). */
    private static String extractPaymentId(Map<String, Object> body, String queryPaymentId) {
        if (body != null && body.get("data") instanceof Map<?, ?> data && data.get("id") != null) {
            String id = data.get("id").toString().trim();
            return id.isEmpty() ? null : id;
        }
        return queryPaymentId == null || queryPaymentId.isBlank() ? null : queryPaymentId.trim();
    }
}
