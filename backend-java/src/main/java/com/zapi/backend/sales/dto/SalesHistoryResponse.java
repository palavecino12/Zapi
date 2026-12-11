package com.zapi.backend.sales.dto;

import com.zapi.backend.sales.SaleStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Respuesta de GET /api/sales/history: ventas pagadas agrupadas por día (hora de Argentina).
 *
 * {
 *   "history": [
 *     { "date": "2026-11-20", "totalSales": 2, "totalAmount": 4500,
 *       "sales": [ { "id": 10, "total": 2500, "status": "PAID", "createdAt": "...",
 *                    "items": [ { "id": 1, "quantity": 2, "priceAtSale": 900, "productId": 3,
 *                                 "product": { "id": 3, "code": "...", "name": "Alfajor", "category": "Golosinas" } } ],
 *                    "payment": { "id": 7, "providerPaymentId": "123", "amount": 2500,
 *                                 "paymentMethod": "account_money", "createdAt": "..." } } ] }
 *   ]
 * }
 */

/**
 * Respuesta de GET /api/sales/history?date=YYYY-MM-DD: ventas pagadas de un día (hora de Argentina).
 *
 * { "date": "2026-11-20", "totalSales": 2, "totalAmount": 4500, "sales": [ ... ] }
 */
public record SalesHistoryResponse(String date, int totalSales, BigDecimal totalAmount, List<SaleDTO> sales) {


    public record Day(String date, int totalSales, BigDecimal totalAmount, List<SaleDTO> sales) {
    }

    public record SaleDTO(
            Integer id,
            BigDecimal total,
            SaleStatus status,
            Instant createdAt,
            List<ItemDTO> items,
            PaymentDTO payment
    ) {
    }

    public record ItemDTO(Integer id, Integer quantity, BigDecimal priceAtSale, Integer productId, ProductDTO product) {
    }

    public record ProductDTO(Integer id, String code, String name, String category) {
    }

    public record PaymentDTO(Integer id, String providerPaymentId, BigDecimal amount, String paymentMethod, Instant createdAt) {
    }
}
