package com.zapi.backend.ai;

import com.zapi.backend.IntegrationTestSupport;
import com.zapi.backend.products.Product;
import com.zapi.backend.sales.SaleStatus;
import com.zapi.backend.shared.exception.ApiException;
import com.zapi.backend.users.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * POST /api/ai/statistics-insights con Gemini simulado (@MockitoBean): nunca se llama a la API real.
 *
 * "Hoy" es el viernes 20/11/2026. Datos: Coca (stock 10), Alfajor (stock 2, stock bajo),
 * Agua (stock 0, agotada) y un cliente "cliente-secreto" que NO debe llegar a Gemini.
 */
class AiControllerTest extends IntegrationTestSupport {

    private static final String URL = "/api/ai/statistics-insights";

    @MockitoBean
    private GeminiClient geminiClient;

    @BeforeEach
    void seed() {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        Product alfajor = createProduct("222", "Alfajor", "900", 2, "Golosinas", true);
        Product agua = createProduct("333", "Agua", "700", 0, "Bebidas", true);
        createUser("cliente-secreto", "clave-secreta-123", Role.EMPLOYEE, true);

        createSale(SaleStatus.PAID, "2026-11-20T13:00:00", coca, 2);              // hoy: 3000
        createSale(SaleStatus.PAID, "2026-11-16T15:00:00", alfajor, 3, agua, 1);   // semana: 3400
        createSale(SaleStatus.PAID, "2026-03-10T15:00:00", coca, 4);              // año: 6000
        createSale(SaleStatus.CANCELLED, "2026-11-18T14:00:00", alfajor, 1);

        when(geminiClient.generate(anyString(), anyString())).thenReturn("Resumen de prueba.\n- Consejo 1\n- Consejo 2");
    }

    @Test
    void requiereAdministradorComoLasEstadisticas() throws Exception {
        mockMvc.perform(post(URL + "?period=week"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post(URL + "?period=week").header("Authorization", employeeToken()))
                .andExpect(status().isForbidden());

        verify(geminiClient, never()).generate(anyString(), anyString());
    }

    @Test
    void soloAceptaPost() throws Exception {
        mockMvc.perform(get(URL + "?period=week").header("Authorization", adminToken()))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void periodoInvalidoNoLlamaALaIa() throws Exception {
        mockMvc.perform(post(URL + "?period=decada").header("Authorization", adminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El período debe ser day, week, month o year"));

        verify(geminiClient, never()).generate(anyString(), anyString());
    }

    @Test
    void semanaDevuelveElResumenConLasFechasDelPeriodo() throws Exception {
        mockMvc.perform(post(URL + "?period=week").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period").value("week"))
                .andExpect(jsonPath("$.from").value("2026-11-14"))
                .andExpect(jsonPath("$.to").value("2026-11-20"))
                .andExpect(jsonPath("$.summary").value("Resumen de prueba.\n- Consejo 1\n- Consejo 2"));
    }

    @Test
    void cadaFiltroUsaSusFechas() throws Exception {
        expectDates("day", "2026-11-20", "2026-11-20");
        expectDates("week", "2026-11-14", "2026-11-20");
        expectDates("month", "2026-11-01", "2026-11-20");
        expectDates("year", "2026-01-01", "2026-11-20");
        // Sin period se usa week, igual que en las estadísticas.
        expectDates("", "2026-11-14", "2026-11-20");
    }

    @Test
    void lasCifrasLasCalculaElBackYNoIncluyenDatosPersonales() throws Exception {
        mockMvc.perform(post(URL + "?period=week").header("Authorization", adminToken()))
                .andExpect(status().isOk());

        ArgumentCaptor<String> system = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> input = ArgumentCaptor.forClass(String.class);
        verify(geminiClient).generate(system.capture(), input.capture());

        assertThat(system.getValue()).contains("Usá SOLO los datos que recibís");
        assertThat(input.getValue())
                .contains("Período: Últimos 7 días (desde 2026-11-14 hasta 2026-11-20")
                .contains("\"ingresosTotales\" : 6400")      // 3000 + 3400, la venta de marzo queda afuera
                .contains("\"ventasPagadas\" : 2")
                .contains("\"canceladas\" : 1")
                .contains("\"productosParaReponer\"")
                .contains("\"umbralStockBajo\" : 5");
        // Alfajor (3 vendidos, stock 2) es más urgente que Agua (1 vendida, stock 0).
        assertThat(input.getValue().indexOf("\"Alfajor\"", input.getValue().indexOf("productosParaReponer")))
                .isLessThan(input.getValue().indexOf("\"Agua\"", input.getValue().indexOf("productosParaReponer")));
        // Nada de usuarios, contraseñas ni pagos.
        assertThat(input.getValue())
                .doesNotContain("cliente-secreto")
                .doesNotContain("admin")
                .doesNotContain("clave-secreta")
                .doesNotContain("providerPaymentId");
    }

    @Test
    void sinVentasIgualConsultaYAvisaConCeros() throws Exception {
        paymentRepository.deleteAll();
        saleItemRepository.deleteAll();
        saleRepository.deleteAll();

        mockMvc.perform(post(URL + "?period=day").header("Authorization", adminToken()))
                .andExpect(status().isOk());

        ArgumentCaptor<String> input = ArgumentCaptor.forClass(String.class);
        verify(geminiClient).generate(anyString(), input.capture());
        assertThat(input.getValue())
                .contains("\"ventasPagadas\" : 0")
                .contains("\"ingresosPorFecha\" : [ ]");
    }

    @Test
    void erroresDeGeminiLleganConMensajeClaro() throws Exception {
        when(geminiClient.generate(anyString(), anyString()))
                .thenThrow(new ApiException(HttpStatus.TOO_MANY_REQUESTS, GeminiClient.RATE_LIMITED));

        mockMvc.perform(post(URL + "?period=month").header("Authorization", adminToken()))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value(GeminiClient.RATE_LIMITED));
    }

    private void expectDates(String period, String from, String to) throws Exception {
        mockMvc.perform(post(URL + "?period=" + period).header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value(from))
                .andExpect(jsonPath("$.to").value(to));
    }
}
