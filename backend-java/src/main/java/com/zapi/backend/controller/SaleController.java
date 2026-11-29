package com.zapi.backend.controller;

import com.zapi.backend.dto.sale.CheckoutRequest;
import com.zapi.backend.dto.sale.CheckoutResponse;
import com.zapi.backend.dto.sale.SalesHistoryResponse;
import com.zapi.backend.dto.sale.SalesStatisticsResponse;
import com.zapi.backend.service.SaleService;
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

    /** GET /api/sales/history (ADMIN): ventas pagadas agrupadas por día. */
    @GetMapping("/history")
    public SalesHistoryResponse history() {
        return saleService.getSalesHistory();
    }

    /** GET /api/sales/statistics (ADMIN): estadísticas generales heredadas de Node. */
    @GetMapping("/statistics")
    public SalesStatisticsResponse statistics() {
        return saleService.getStatistics();
    }
}
