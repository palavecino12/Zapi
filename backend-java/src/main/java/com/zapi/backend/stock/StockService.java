package com.zapi.backend.stock;

import com.zapi.backend.products.dto.ProductResponse;
import com.zapi.backend.stock.dto.ReviewStockRequest;
import com.zapi.backend.stock.dto.ReviewStockResponse;
import com.zapi.backend.products.Product;
import com.zapi.backend.shared.exception.ApiException;
import com.zapi.backend.products.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Gestión de stock: reposición (sumar unidades) y revisión de stock físico.
 * En Node estas funciones estaban dentro del service de productos; acá se separaron
 * para que cada clase tenga una sola responsabilidad.
 */
@Service
@Transactional
public class StockService {

    private final ProductRepository productRepository;

    public StockService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Suma unidades al stock de un producto activo -> PATCH /api/products/{code}/stock
     */
    public ProductResponse addStock(String code, int quantity) {
        // Primero verificamos que el producto exista.
        Product product = productRepository.findByCode(code)
                .orElseThrow(() -> ApiException.notFound("El producto no existe."));

        // Validamos que el producto esté activo.
        if (!product.isActive()) {
            throw ApiException.conflict("No se puede agregar stock a un producto inactivo.");
        }

        // Validamos que la cantidad sea positiva (el DTO ya lo valida; esto protege otros usos del service).
        if (quantity <= 0) {
            throw ApiException.badRequest("La cantidad debe ser un número entero positivo.");
        }

        // UPDATE atómico en la base y releemos el producto actualizado.
        productRepository.incrementStock(code, quantity);

        Product updated = productRepository.findByCode(code)
                .orElseThrow(() -> ApiException.notFound("El producto no existe."));
        return ProductResponse.from(updated);
    }

    /**
     * Revisión de stock físico -> POST /api/products/review-stock
     *
     * El administrador cuenta la mercadería real y la envía. Por cada producto se compara el stock
     * físico con el de la base, se informa la diferencia y se reemplaza el stock por el físico.
     * Todo ocurre en UNA transacción: si un producto no existe, no se modifica ninguno.
     */
    public ReviewStockResponse reviewStock(ReviewStockRequest request) {
        List<ReviewStockRequest.Item> items = request.products();

        // Validamos que los códigos no estén repetidos.
        Set<String> codes = new HashSet<>();
        for (ReviewStockRequest.Item item : items) {
            if (!codes.add(item.code())) {
                throw ApiException.badRequest("No puedes enviar productos repetidos.");
            }
        }

        // Buscamos los productos activos y verificamos que estén todos.
        List<Product> databaseProducts = productRepository.findByCodeInAndIsActiveTrue(codes);
        if (databaseProducts.size() != items.size()) {
            throw ApiException.notFound("Uno o más productos no existen o están inactivos.");
        }

        // Mapa código -> producto para encontrar cada uno rápidamente.
        Map<String, Product> productsByCode = databaseProducts.stream()
                .collect(Collectors.toMap(Product::getCode, Function.identity()));

        List<ReviewStockResponse.Result> results = new ArrayList<>();

        // Recorremos en el mismo orden en que los envió el frontend.
        for (ReviewStockRequest.Item item : items) {
            Product product = productsByCode.get(item.code());

            int databaseStock = product.getStock();
            int physicalStock = item.physicalStock();
            int difference = Math.abs(physicalStock - databaseStock);

            String status;
            if (physicalStock == databaseStock) {
                status = "correct";
            } else if (physicalStock < databaseStock) {
                status = "missing";
            } else {
                status = "surplus";
            }

            results.add(new ReviewStockResponse.Result(
                    new ReviewStockResponse.ProductSummary(product.getCode(), product.getName()),
                    databaseStock,
                    physicalStock,
                    difference,
                    status
            ));

            // Actualizamos el stock; Hibernate hace los UPDATE al confirmar la transacción.
            product.setStock(physicalStock);
        }

        return new ReviewStockResponse("Revisión de stock completada.", results);
    }
}
