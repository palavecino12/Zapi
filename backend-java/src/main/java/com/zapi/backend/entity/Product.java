
package com.zapi.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity //Le indica a Spring Boot que esta clase Java es una entidad de persistencia, lo que significa que se mapeará a una tabla en la base de datos.
@Table(name = "Product")//Define explícitamente el nombre que tendrá la tabla en la base de datos.
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock;

    @Column( nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private String category;

    /**
     * Constructor vacío (sin argumentos).
     * Es estrictamente obligatorio para JPA/Hibernate. Al consultar la base de datos,
     * el framework necesita instanciar la clase usando este constructor antes de
     * asignar los valores a cada atributo mediante reflexión.
     */

    public Product() {
    }

    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
    public void setName(String name){this.name=name;};

    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal price){this.price=price;}

    public Integer getStock() {
        return stock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCategory() {
        return category;
    }
}
