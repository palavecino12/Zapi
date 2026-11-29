package com.zapi.backend.controller;

import com.zapi.backend.dto.product.AddStockRequest;
import com.zapi.backend.dto.product.ProductOperationResponse;
import com.zapi.backend.dto.product.ProductResponse;
import com.zapi.backend.dto.product.ReviewStockRequest;
import com.zapi.backend.dto.product.ReviewStockResponse;
import com.zapi.backend.service.StockService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints de stock (solo ADMIN). Comparten la ruta base /api/products con ProductController
 * para mantener las mismas URLs que el backend Node.js.
 */
@RestController
@RequestMapping("/api/products")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    /** PATCH /api/products/{code}/stock  body: { "quantity": 10 } */
    @PatchMapping("/{code}/stock")
    public ProductOperationResponse addStock(@PathVariable String code, @Valid @RequestBody AddStockRequest request) {
        ProductResponse product = stockService.addStock(code, request.quantity());
        return new ProductOperationResponse("Stock actualizado correctamente", product);
    }

    /** POST /api/products/review-stock  body: { "products": [ { "code": "...", "physicalStock": 5 } ] } */
    @PostMapping("/review-stock")
    public ReviewStockResponse reviewStock(@Valid @RequestBody ReviewStockRequest request) {
        return stockService.reviewStock(request);
    }
}
