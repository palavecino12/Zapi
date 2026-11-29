package com.zapi.backend.products;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Producto del kiosco. Se mapea a la tabla `Product` creada por Prisma.
 *
 * IMPORTANTE sobre fechas: Prisma guarda todas las fechas en UTC. Por eso todos los
 * LocalDateTime de las entidades representan una hora UTC (ver BackendJavaApplication,
 * que fija la zona horaria de la JVM en UTC).
 */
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

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private String category;

    // Borrado lógico: un producto "oculto" tiene isActive = false y no se muestra al cliente.
    @Column(nullable = false)
    private Boolean isActive = true;

    /**
     * Constructor vacío (sin argumentos).
     * Es estrictamente obligatorio para JPA/Hibernate. Al consultar la base de datos,
     * el framework necesita instanciar la clase usando este constructor antes de
     * asignar los valores a cada atributo mediante reflexión.
     */
    public Product() {
    }

    public Product(String code, String name, BigDecimal price, Integer stock, String category) {
        this.code = code;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.isActive = true;
    }

    /**
     * Se ejecuta automáticamente antes del INSERT.
     * Reemplaza al @default(now()) de Prisma: Hibernate envía todas las columnas,
     * así que la fecha tiene que completarse desde Java (en UTC).
     */
    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now(ZoneOffset.UTC);
        }
        if (isActive == null) {
            isActive = true;
        }
    }

    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
