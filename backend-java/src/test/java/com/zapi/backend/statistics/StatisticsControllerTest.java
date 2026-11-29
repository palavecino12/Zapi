package com.zapi.backend.statistics;

import com.zapi.backend.IntegrationTestSupport;
import com.zapi.backend.products.Product;
import com.zapi.backend.sales.SaleStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Endpoints de estadísticas con datos controlados.
 *
 * "Hoy" es el viernes 20/11/2026 (12:00 en Argentina). Ventas cargadas (fechas en UTC):
 *
 *  S1  PAID       20/11 13:00 UTC (20/11 AR)  Coca x2                 = 3000
 *  S2  PAID       20/11 02:00 UTC (19/11 AR)  Alfajor x3              = 2700   <- caso borde de zona horaria
 *  S3  PAID       16/11 15:00 UTC (16/11 AR)  Coca x1 + Agua x2       = 2900
 *  S10 PAID       16/11 16:00 UTC (16/11 AR)  Alfajor x1              =  900
 *  S8  PAID       14/11 03:30 UTC (14/11 AR)  Alfajor x1              =  900   <- primer día de la semana
 *  S9  PAID       14/11 02:30 UTC (13/11 AR)  Agua x1                 =  700   <- fuera de la semana
 *  S6  PAID       05/11 15:00 UTC (05/11 AR)  Alfajor x10             = 9000
 *  S7  PAID       10/03 15:00 UTC (10/03 AR)  Coca x4                 = 6000
 *  S4  PENDING    20/11 14:00 UTC             Coca x1
 *  S5  CANCELLED  18/11 14:00 UTC             Alfajor x1
 *
 * Semana (14/11 a 20/11): S1, S2, S3, S10, S8 -> 5 ventas, $10400, 10 unidades.
 */
class StatisticsControllerTest extends IntegrationTestSupport {

    @BeforeEach
    void seed() {
        Product coca = createProduct("111", "Coca Cola", "1500", 10, "Bebidas", true);
        Product alfajor = createProduct("222", "Alfajor", "900", 20, "Golosinas", true);
        Product agua = createProduct("333", "Agua", "700", 3, "Bebidas", true);
        createProduct("444", "Chicle", "200", 0, "Golosinas", true);
        createProduct("555", "Oculto", "100", 0, "Golosinas", false);

        createSale(SaleStatus.PAID, "2026-11-20T13:00:00", coca, 2);
        createSale(SaleStatus.PAID, "2026-11-20T02:00:00", alfajor, 3);
        createSale(SaleStatus.PAID, "2026-11-16T15:00:00", coca, 1, agua, 2);
        createSale(SaleStatus.PAID, "2026-11-16T16:00:00", alfajor, 1);
        createSale(SaleStatus.PAID, "2026-11-14T03:30:00", alfajor, 1);
        createSale(SaleStatus.PAID, "2026-11-14T02:30:00", agua, 1);
        createSale(SaleStatus.PAID, "2026-11-05T15:00:00", alfajor, 10);
        createSale(SaleStatus.PAID, "2026-03-10T15:00:00", coca, 4);
        createSale(SaleStatus.PENDING, "2026-11-20T14:00:00", coca, 1);
        createSale(SaleStatus.CANCELLED, "2026-11-18T14:00:00", alfajor, 1);
    }

    @Test
    void estadisticasRequierenAdministrador() throws Exception {
        mockMvc.perform(get("/api/statistics/summary?period=week"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/statistics/summary?period=week").header("Authorization", employeeToken()))
                .andExpect(status().isForbidden());
    }

    @Test
    void resumenDeLaSemana() throws Exception {
        mockMvc.perform(get("/api/statistics/summary?period=week").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period").value("week"))
                .andExpect(jsonPath("$.totalRevenue").value(10400))
                .andExpect(jsonPath("$.totalSales").value(5))
                .andExpect(jsonPath("$.averageTicket").value(2080))
                .andExpect(jsonPath("$.totalUnitsSold").value(10));
    }

    @Test
    void resumenDeHoyDelMesYDelAnio() throws Exception {
        mockMvc.perform(get("/api/statistics/summary?period=day").header("Authorization", adminToken()))
                .andExpect(jsonPath("$.totalRevenue").value(3000))
                .andExpect(jsonPath("$.totalSales").value(1));

        mockMvc.perform(get("/api/statistics/summary?period=month").header("Authorization", adminToken()))
                .andExpect(jsonPath("$.totalRevenue").value(20100))
                .andExpect(jsonPath("$.totalSales").value(7));

        mockMvc.perform(get("/api/statistics/summary?period=year").header("Authorization", adminToken()))
                .andExpect(jsonPath("$.totalRevenue").value(26100))
                .andExpect(jsonPath("$.totalSales").value(8));
    }

    @Test
    void periodoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/statistics/summary?period=decade").header("Authorization", adminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El período debe ser day, week, month o year"));
    }

    @Test
    void evolucionDeIngresosSemanalUsaLaZonaHorariaDeArgentina() throws Exception {
        mockMvc.perform(get("/api/statistics/revenue?period=week").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period").value("week"))
                .andExpect(jsonPath("$.data", hasSize(7)))
                .andExpect(jsonPath("$.data[0].date").value("14 Nov"))
                .andExpect(jsonPath("$.data[0].revenue").value(900))
                .andExpect(jsonPath("$.data[1].revenue").value(0))
                .andExpect(jsonPath("$.data[2].date").value("16 Nov"))
                .andExpect(jsonPath("$.data[2].revenue").value(3800))
                // S2 se guardó el 20/11 a las 02:00 UTC, pero en Argentina era el 19/11.
                .andExpect(jsonPath("$.data[5].date").value("19 Nov"))
                .andExpect(jsonPath("$.data[5].revenue").value(2700))
                .andExpect(jsonPath("$.data[6].date").value("20 Nov"))
                .andExpect(jsonPath("$.data[6].revenue").value(3000));
    }

    @Test
    void evolucionDeIngresosDiariaMensualYAnual() throws Exception {
        mockMvc.perform(get("/api/statistics/revenue?period=day").header("Authorization", adminToken()))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].date").value("Hoy"))
                .andExpect(jsonPath("$.data[0].revenue").value(3000));

        mockMvc.perform(get("/api/statistics/revenue?period=month").header("Authorization", adminToken()))
                .andExpect(jsonPath("$.data", hasSize(20)))
                .andExpect(jsonPath("$.data[0].date").value("1 Nov"))
                .andExpect(jsonPath("$.data[4].revenue").value(9000));

        mockMvc.perform(get("/api/statistics/revenue?period=year").header("Authorization", adminToken()))
                .andExpect(jsonPath("$.data", hasSize(11)))
                .andExpect(jsonPath("$.data[0].date").value("Ene"))
                .andExpect(jsonPath("$.data[2].date").value("Mar"))
                .andExpect(jsonPath("$.data[2].revenue").value(6000))
                .andExpect(jsonPath("$.data[10].date").value("Nov"))
                .andExpect(jsonPath("$.data[10].revenue").value(20100));
    }

    @Test
    void productosMasVendidosDeLaSemana() throws Exception {
        mockMvc.perform(get("/api/statistics/top-products?period=week").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].name").value("Alfajor"))
                .andExpect(jsonPath("$[0].quantity").value(5))
                .andExpect(jsonPath("$[1].name").value("Coca Cola"))
                .andExpect(jsonPath("$[1].quantity").value(3))
                .andExpect(jsonPath("$[2].name").value("Agua"));

        mockMvc.perform(get("/api/statistics/top-products?period=week&limit=1").header("Authorization", adminToken()))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void estadoDeLasVentasIncluyeLosCuatroEstados() throws Exception {
        mockMvc.perform(get("/api/statistics/sale-status?period=week").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[0].quantity").value(1))
                .andExpect(jsonPath("$[1].status").value("PAID"))
                .andExpect(jsonPath("$[1].quantity").value(5))
                .andExpect(jsonPath("$[2].status").value("CANCELLED"))
                .andExpect(jsonPath("$[2].quantity").value(1))
                .andExpect(jsonPath("$[3].status").value("EXPIRED"))
                .andExpect(jsonPath("$[3].quantity").value(0));
    }

    @Test
    void estadoDelInventarioSoloCuentaProductosActivos() throws Exception {
        mockMvc.perform(get("/api/statistics/stock").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"))
                .andExpect(jsonPath("$[0].quantity").value(2))
                .andExpect(jsonPath("$[1].status").value("LOW"))
                .andExpect(jsonPath("$[1].quantity").value(1))
                .andExpect(jsonPath("$[2].status").value("OUT_OF_STOCK"))
                .andExpect(jsonPath("$[2].quantity").value(1));
    }

    @Test
    void ingresosPorCategoria() throws Exception {
        mockMvc.perform(get("/api/statistics/categories?period=week").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].category").value("Bebidas"))
                .andExpect(jsonPath("$[0].revenue").value(5900))
                .andExpect(jsonPath("$[1].category").value("Golosinas"))
                .andExpect(jsonPath("$[1].revenue").value(4500));
    }

    @Test
    void analisisPorRangoDeFechas() throws Exception {
        mockMvc.perform(get("/api/statistics/by-date?from=2026-11-13&to=2026-11-14").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revenue").value(1600))
                .andExpect(jsonPath("$.sales").value(2))
                .andExpect(jsonPath("$.units").value(2))
                .andExpect(jsonPath("$.days", hasSize(2)))
                .andExpect(jsonPath("$.days[0].date").value("2026-11-13"));
    }

    @Test
    void rangoDeFechasInvertidoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/statistics/by-date?from=2026-11-20&to=2026-11-01").header("Authorization", adminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La fecha 'from' no puede ser posterior a 'to'"));
    }

    @Test
    void rangoDeFechasSinParametrosDevuelve400() throws Exception {
        mockMvc.perform(get("/api/statistics/by-date?from=2026-11-01").header("Authorization", adminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro 'to' es obligatorio"));
    }

    @Test
    void promedioPorDiaDeLaSemana() throws Exception {
        // Jueves del 1 al 20 de noviembre: 5, 12 y 19 -> (9000 + 0 + 2700) / 3 = 3900
        mockMvc.perform(get("/api/statistics/weekday-average?month=11&year=2026").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[0].weekday").value("lun"))
                .andExpect(jsonPath("$[3].weekday").value("jue"))
                .andExpect(jsonPath("$[3].revenue").value(3900))
                .andExpect(jsonPath("$[3].sales").value(0.7))
                .andExpect(jsonPath("$[3].units").value(4.3));
    }

    @Test
    void promedioDeUnMesFuturoEstaVacio() throws Exception {
        mockMvc.perform(get("/api/statistics/weekday-average?month=12&year=2026").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void mesInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/statistics/weekday-average?month=13&year=2026").header("Authorization", adminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El mes debe estar entre 1 y 12"));
    }

    @Test
    void mejoresDiasDelMes() throws Exception {
        mockMvc.perform(get("/api/statistics/best-day?month=11&year=2026").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revenue.date").value("2026-11-05"))
                .andExpect(jsonPath("$.revenue.revenue").value(9000))
                .andExpect(jsonPath("$.sales.date").value("2026-11-16"))
                .andExpect(jsonPath("$.sales.sales").value(2))
                .andExpect(jsonPath("$.units.date").value("2026-11-05"))
                .andExpect(jsonPath("$.units.units").value(10));
    }

    @Test
    void mejoresDiasDeUnMesSinVentas() throws Exception {
        mockMvc.perform(get("/api/statistics/best-day?month=1&year=2026").header("Authorization", adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revenue").isEmpty())
                .andExpect(jsonPath("$.sales").isEmpty())
                .andExpect(jsonPath("$.units").isEmpty());
    }
}
