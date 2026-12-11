package com.zapi.backend.sales;

import com.zapi.backend.IntegrationTestSupport;
import com.zapi.backend.products.Product;
import com.zapi.backend.payments.mercadopago.MercadoPagoDtos;
import com.zapi.backend.payments.mercadopago.MercadoPagoException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checkout (inicio de la compra) e historial de ventas.
 * Mercado Pago está simulado: se verifica QUÉ le enviaríamos, sin llamar a la API real.
 */
class SaleControllerTest extends IntegrationTestSupport {

    private static final String MP_URL = "https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=pref-1";

    @Test
    void checkoutCreaVentaPendienteYDevuelveUrlDeMercadoPago() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        Product alfajor = createProduct("222", "Alfajor", "900.50", 5, "Golosinas", true);
        when(mercadoPagoClient.createPreference(any()))
                .thenReturn(new MercadoPagoDtos.PreferenceResponse("pref-1", MP_URL, null));

        mockMvc.perform(post("/api/sales/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cart": [ { "productId": %d, "quantity": 2 }, { "productId": %d, "quantity": 1 } ] }
                                """.formatted(coca.getId(), alfajor.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value(MP_URL));

        // Se guardó la venta PENDING con el total calculado en el servidor.
        List<Sale> sales = saleRepository.findAll();
        assertThat(sales).hasSize(1);
        Sale sale = sales.get(0);
        assertThat(sale.getStatus()).isEqualTo(SaleStatus.PENDING);
        assertThat(sale.getTotal()).isEqualByComparingTo("3900.50");
        assertThat(saleItemRepository.count()).isEqualTo(2);

        // El stock NO se descuenta en el checkout (se descuenta cuando se confirma el pago).
        assertThat(productRepository.findById(coca.getId()).orElseThrow().getStock()).isEqualTo(10);

        // Lo que se envió a Mercado Pago.
        ArgumentCaptor<MercadoPagoDtos.PreferenceRequest> captor = ArgumentCaptor.forClass(MercadoPagoDtos.PreferenceRequest.class);
        verify(mercadoPagoClient).createPreference(captor.capture());
        MercadoPagoDtos.PreferenceRequest request = captor.getValue();
        assertThat(request.externalReference()).isEqualTo(String.valueOf(sale.getId()));
        assertThat(request.items()).hasSize(2);
        assertThat(request.items().get(0).unitPrice()).isEqualByComparingTo(new BigDecimal("1500"));
        assertThat(request.items().get(0).currencyId()).isEqualTo("ARS");
        assertThat(request.backUrls().success()).isEqualTo("http://localhost:5173/success");
        assertThat(request.backUrls().failure()).isEqualTo("http://localhost:5173/error");
        assertThat(request.notificationUrl()).isEqualTo("http://localhost:8080/api/payments/webhook");
        assertThat(request.autoReturn()).isEqualTo("approved");
    }

    @Test
    void checkoutConStockInsuficienteDevuelve409() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 1, "Bebidas", true);

        mockMvc.perform(post("/api/sales/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cart": [ { "productId": %d, "quantity": 3 } ] }
                                """.formatted(coca.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Stock insuficiente para Coca Cola."));

        assertThat(saleRepository.count()).isZero();
        verify(mercadoPagoClient, never()).createPreference(any());
    }

    @Test
    void checkoutConProductoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(post("/api/sales/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cart": [ { "productId": 9999, "quantity": 1 } ] }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Uno o más productos no existen"));
    }

    @Test
    void checkoutConProductoOcultoDevuelve404() throws Exception {
        Product oculto = createProduct("333", "Oculto", "100", 10, "Golosinas", false);

        mockMvc.perform(post("/api/sales/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cart": [ { "productId": %d, "quantity": 1 } ] }
                                """.formatted(oculto.getId())))
                .andExpect(status().isNotFound());
    }

    @Test
    void checkoutConCarritoVacioDevuelve400() throws Exception {
        mockMvc.perform(post("/api/sales/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cart": [] }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El carrito no puede estar vacío"));
    }

    @Test
    void checkoutConCantidadCeroDevuelve400() throws Exception {
        mockMvc.perform(post("/api/sales/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cart": [ { "productId": 1, "quantity": 0 } ] }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La cantidad debe ser mayor a 0"));
    }

    @Test
    void checkoutCuandoFallaMercadoPagoDevuelve502() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        when(mercadoPagoClient.createPreference(any()))
                .thenThrow(new MercadoPagoException("No se pudo generar el pago con Mercado Pago"));

        mockMvc.perform(post("/api/sales/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cart": [ { "productId": %d, "quantity": 1 } ] }
                                """.formatted(coca.getId())))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("No se pudo generar el pago con Mercado Pago"));
    }

    // ---------------- Historial ----------------

    @Test
    void historialRequiereAdministrador() throws Exception {
        mockMvc.perform(get("/api/sales/history"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void historialDevuelveSoloElDiaPedidoEnHoraDeArgentina() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        Product alfajor = createProduct("222", "Alfajor", "900", 10, "Golosinas", true);

        // 21/11 01:30 UTC = 20/11 22:30 en Argentina -> debe quedar en el día 20.
        createSale(SaleStatus.PAID, "2026-11-21T01:30:00", coca, 1);
        createSale(SaleStatus.PAID, "2026-11-20T18:00:00", alfajor, 2);
        createSale(SaleStatus.PAID, "2026-11-19T15:00:00", coca, 2);
        // Las ventas no pagadas no aparecen en el historial.
        createSale(SaleStatus.PENDING, "2026-11-20T19:00:00", coca, 5);

        mockMvc.perform(get("/api/sales/history").param("date", "2026-11-20")
                        .header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-11-20"))
                .andExpect(jsonPath("$.totalSales").value(2))
                .andExpect(jsonPath("$.totalAmount").value(3300))
                .andExpect(jsonPath("$.sales", hasSize(2)))
                .andExpect(jsonPath("$.sales[0].status").value("PAID"))
                .andExpect(jsonPath("$.sales[0].items[0].product.name").value("Coca Cola"))
                .andExpect(jsonPath("$.sales[0].payment.paymentMethod").value("account_money"));
    }

    @Test
    void historialDeUnDiaSinVentasDevuelveListaVacia() throws Exception {
        mockMvc.perform(get("/api/sales/history").param("date", "2026-11-18")
                        .header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-11-18"))
                .andExpect(jsonPath("$.totalSales").value(0))
                .andExpect(jsonPath("$.totalAmount").value(0))
                .andExpect(jsonPath("$.sales", hasSize(0)));
    }

    @Test
    void historialConFechaInvalidaDevuelve400() throws Exception {
        mockMvc.perform(get("/api/sales/history").param("date", "20-11-2026")
                        .header("Authorization", adminToken()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void estadisticasGeneralesHeredadas() throws Exception {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        createSale(SaleStatus.PAID, "2026-11-20T15:00:00", coca, 2);
        createSale(SaleStatus.PENDING, "2026-11-20T16:00:00", coca, 1);

        mockMvc.perform(get("/api/sales/statistics").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSales").value(1))
                .andExpect(jsonPath("$.totalRevenue").value(3000))
                .andExpect(jsonPath("$.revenueByDay[0].date").value("2026-11-20"))
                .andExpect(jsonPath("$.topProducts[0].name").value("Coca Cola"))
                .andExpect(jsonPath("$.topProducts[0].quantity").value(2));
    }
}
