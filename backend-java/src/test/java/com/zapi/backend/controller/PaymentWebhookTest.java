package com.zapi.backend.controller;

import com.zapi.backend.IntegrationTestSupport;
import com.zapi.backend.entity.Product;
import com.zapi.backend.entity.Sale;
import com.zapi.backend.entity.SaleStatus;
import com.zapi.backend.integration.mercadopago.MercadoPagoDtos;
import com.zapi.backend.integration.mercadopago.MercadoPagoException;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Webhook de Mercado Pago (simulado): confirmación del pago, idempotencia y transacción.
 */
class PaymentWebhookTest extends IntegrationTestSupport {

    private static final String WEBHOOK_BODY = """
            { "type": "payment", "data": { "id": "123" } }
            """;

    private void stubPayment(String status, Sale sale, String amount) {
        when(mercadoPagoClient.getPayment("123")).thenReturn(new MercadoPagoDtos.PaymentInfo(
                123L, status, String.valueOf(sale.getId()), new BigDecimal(amount), "account_money"));
    }

    private void sendWebhook() throws Exception {
        mockMvc.perform(post("/api/payments/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WEBHOOK_BODY))
                .andExpect(status().isOk());
    }

    @Test
    void pagoAprobadoMarcaLaVentaComoPagadaYDescuentaStock() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        Sale sale = createSale(SaleStatus.PENDING, "2026-11-20T14:00:00", coca, 2);
        stubPayment("approved", sale, "3000");

        sendWebhook();

        assertThat(saleRepository.findById(sale.getId()).orElseThrow().getStatus()).isEqualTo(SaleStatus.PAID);
        assertThat(paymentRepository.existsByProviderPaymentId("123")).isTrue();
        assertThat(productRepository.findById(coca.getId()).orElseThrow().getStock()).isEqualTo(8);
    }

    @Test
    void elMismoWebhookDosVecesSoloSeProcesaUnaVez() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        Sale sale = createSale(SaleStatus.PENDING, "2026-11-20T14:00:00", coca, 2);
        stubPayment("approved", sale, "3000.00");

        sendWebhook();
        sendWebhook();

        assertThat(paymentRepository.count()).isEqualTo(1);
        assertThat(productRepository.findById(coca.getId()).orElseThrow().getStock()).isEqualTo(8);
    }

    @Test
    void pagoNoAprobadoNoModificaNada() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        Sale sale = createSale(SaleStatus.PENDING, "2026-11-20T14:00:00", coca, 2);
        stubPayment("pending", sale, "3000");

        sendWebhook();

        assertThat(saleRepository.findById(sale.getId()).orElseThrow().getStatus()).isEqualTo(SaleStatus.PENDING);
        assertThat(paymentRepository.count()).isZero();
        assertThat(productRepository.findById(coca.getId()).orElseThrow().getStock()).isEqualTo(10);
    }

    @Test
    void montoDistintoAlTotalNoConfirmaLaVenta() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        Sale sale = createSale(SaleStatus.PENDING, "2026-11-20T14:00:00", coca, 2);
        stubPayment("approved", sale, "2999.99");

        sendWebhook();

        assertThat(saleRepository.findById(sale.getId()).orElseThrow().getStatus()).isEqualTo(SaleStatus.PENDING);
        assertThat(paymentRepository.count()).isZero();
    }

    @Test
    void sinStockAlConfirmarSeDeshaceTodaLaTransaccion() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        Product alfajor = createProduct("222", "Alfajor", "900", 5, "Golosinas", true);
        Sale sale = createSale(SaleStatus.PENDING, "2026-11-20T14:00:00", coca, 1, alfajor, 1);

        // Entre el checkout y el pago, alguien se llevó todos los alfajores.
        alfajor.setStock(0);
        productRepository.save(alfajor);
        stubPayment("approved", sale, "2400");

        sendWebhook();

        assertThat(saleRepository.findById(sale.getId()).orElseThrow().getStatus()).isEqualTo(SaleStatus.PENDING);
        assertThat(paymentRepository.count()).isZero();
        // La coca se había descontado dentro de la transacción, pero el rollback lo deshizo.
        assertThat(productRepository.findById(coca.getId()).orElseThrow().getStock()).isEqualTo(10);
    }

    @Test
    void notificacionSinIdDePagoSeIgnora() throws Exception {
        mockMvc.perform(post("/api/payments/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());

        verify(mercadoPagoClient, never()).getPayment(anyString());
    }

    @Test
    void notificacionDeOtroTipoSeIgnora() throws Exception {
        mockMvc.perform(post("/api/payments/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "type": "merchant_order", "data": { "id": "999" } }
                                """))
                .andExpect(status().isOk());

        verify(mercadoPagoClient, never()).getPayment(anyString());
    }

    @Test
    void siMercadoPagoFallaIgualSeResponde200() throws Exception {
        when(mercadoPagoClient.getPayment("123")).thenThrow(new MercadoPagoException("caído"));

        sendWebhook();
    }
}
