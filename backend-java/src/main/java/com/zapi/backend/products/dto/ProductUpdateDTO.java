package com.zapi.backend.products.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Datos que se pueden editar de un producto: solo nombre y precio.
 * Body de PUT /api/products/{code}  ->  { "name": "Coca Cola 500ml", "price": 1800 }
 *
 * Las anotaciones reemplazan al updateProductSchema (Zod) de Node; los mensajes son los mismos.
 */
public class ProductUpdateDTO {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a 0")
    private BigDecimal price;

    public ProductUpdateDTO() {
    }

    public ProductUpdateDTO(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
