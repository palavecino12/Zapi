package com.zapi.backend.sales;

import com.zapi.backend.payments.Payment;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa una compra. Se crea (en estado PENDING) antes de redirigir al cliente a Mercado Pago.
 * Tabla `Sale`.
 */
@Entity
@Table(name = "Sale")
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    // Se guarda como texto ('PENDING', 'PAID', ...) igual que el ENUM de MySQL.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SaleStatus status = SaleStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Una venta tiene muchos items. "mappedBy" indica que la FK está en SaleItem.saleId.
    // cascade = PERSIST: al guardar la venta también se guardan sus items nuevos.
    @OneToMany(mappedBy = "sale", cascade = CascadeType.PERSIST)
    private List<SaleItem> items = new ArrayList<>();

    // El pago existe solo cuando Mercado Pago lo confirmó (relación 1 a 1 opcional).
    @OneToOne(mappedBy = "sale", fetch = FetchType.LAZY)
    private Payment payment;

    public Sale() {
    }

    public Sale(BigDecimal total) {
        this.total = total;
        this.status = SaleStatus.PENDING;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now(ZoneOffset.UTC);
        }
        if (status == null) {
            status = SaleStatus.PENDING;
        }
    }

    /** Agrega un item manteniendo sincronizados ambos lados de la relación. */
    public void addItem(SaleItem item) {
        item.setSale(this);
        items.add(item);
    }

    public Integer getId() {
        return id;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public SaleStatus getStatus() {
        return status;
    }

    public void setStatus(SaleStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }
}
