package com.zapi.backend.repository;

import com.zapi.backend.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a la tabla Payment.
 */
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    // ¿Ya registramos este pago de Mercado Pago? (evita procesar dos veces el mismo webhook)
    boolean existsByProviderPaymentId(String providerPaymentId);
}
