package com.zapi.backend.products.dto;

import com.zapi.backend.products.Product;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Producto tal como lo devuelve la API (mismos campos que devolvía Prisma en Node).
 * Usar un DTO evita exponer la entidad JPA directamente.
 *
 * createdAt es un Instant: se serializa como "2026-11-20T15:30:00Z" (UTC con la Z),
 * así el navegador lo convierte bien a la hora local.
 */
public record ProductResponse(
        Integer id,
        String code,
        String name,
        BigDecimal price,
        Integer stock,
        Instant createdAt,
        String category,
        boolean isActive
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getCode(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCreatedAt() == null ? null : product.getCreatedAt().toInstant(ZoneOffset.UTC),
                product.getCategory(),
                product.isActive()
        );
    }
}
