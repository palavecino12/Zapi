package com.zapi.backend.sales;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;


import com.zapi.backend.sales.dto.CheckoutRequest;
import com.zapi.backend.sales.dto.CheckoutResponse;
import com.zapi.backend.sales.dto.SalesHistoryResponse;
import com.zapi.backend.sales.dto.SalesStatisticsResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Ventas: checkout del cliente, historial y estadísticas generales.
 */
@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    /** POST /api/sales/checkout (pública): crea la venta y devuelve { "url": "<link de Mercado Pago>" }. */
    @PostMapping("/checkout")
    public CheckoutResponse checkout(@Valid @RequestBody CheckoutRequest request) {
        return new CheckoutResponse(saleService.createCheckout(request.cart()));
    }

    /** GET /api/sales/history?date=YYYY-MM-DD (ADMIN): ventas pagadas de un día. Sin date, usa hoy. */
    @GetMapping("/history")
    public SalesHistoryResponse history(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return saleService.getSalesHistory(date);
    }

    /** GET /api/sales/statistics (ADMIN): estadísticas generales heredadas de Node. */
    @GetMapping("/statistics")
    public SalesStatisticsResponse statistics() {
        return saleService.getStatistics();
    }
}
