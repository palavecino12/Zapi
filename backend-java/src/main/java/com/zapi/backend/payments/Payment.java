package com.zapi.backend.payments;

import com.zapi.backend.sales.Sale;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Pago confirmado por Mercado Pago. Solo se crea cuando el pago fue aprobado.
 * Tabla `Payment`.
 *
 * providerPaymentId es UNIQUE en la base: si Mercado Pago manda dos veces la misma
 * notificación, el segundo INSERT falla y así se evita registrar el pago dos veces.
 */
@Entity
@Table(name = "Payment")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String providerPaymentId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    private String paymentMethod;

    // Dueño de la relación 1 a 1: la FK `saleId` (UNIQUE) está en esta tabla.
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "saleId", nullable = false, unique = true)
    private Sale sale;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Payment() {
    }

    public Payment(String providerPaymentId, BigDecimal amount, String paymentMethod, Sale sale) {
        this.providerPaymentId = providerPaymentId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.sale = sale;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now(ZoneOffset.UTC);
        }
    }

    public Integer getId() {
        return id;
    }

    public String getProviderPaymentId() {
        return providerPaymentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public Sale getSale() {
        return sale;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
