package com.zapi.backend.service;

import com.zapi.backend.entity.Payment;
import com.zapi.backend.entity.Sale;
import com.zapi.backend.entity.SaleItem;
import com.zapi.backend.entity.SaleStatus;
import com.zapi.backend.exception.ApiException;
import com.zapi.backend.integration.mercadopago.MercadoPagoClient;
import com.zapi.backend.integration.mercadopago.MercadoPagoDtos;
import com.zapi.backend.repository.PaymentRepository;
import com.zapi.backend.repository.ProductRepository;
import com.zapi.backend.repository.SaleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Procesa las notificaciones (webhooks) de Mercado Pago. Equivale a modules/payment/service.ts.
 *
 * Nunca confiamos en lo que llega en el webhook: solo usamos el id del pago para CONSULTAR
 * a Mercado Pago (con nuestro token) el estado real del pago. Así nadie puede "fingir" un pago.
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final MercadoPagoClient mercadoPagoClient;
    private final PaymentRepository paymentRepository;
    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final TransactionTemplate transactionTemplate;

    public PaymentService(MercadoPagoClient mercadoPagoClient,
                          PaymentRepository paymentRepository,
                          SaleRepository saleRepository,
                          ProductRepository productRepository,
                          TransactionTemplate transactionTemplate) {
        this.mercadoPagoClient = mercadoPagoClient;
        this.paymentRepository = paymentRepository;
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * Función principal del webhook.
     *
     *  1. Consulta el pago en Mercado Pago.
     *  2. Si no está aprobado, no hace nada.
     *  3. Si ya fue registrado (mismo providerPaymentId), no hace nada (idempotencia).
     *  4. Busca la venta por external_reference y verifica que no esté pagada.
     *  5. Verifica que el monto pagado sea igual al total de la venta.
     *  6. En UNA transacción: descuenta stock, marca la venta como PAID y crea el Payment.
     */
    public void processPayment(String paymentId) {
        // 1. Trae el pago desde Mercado Pago.
        MercadoPagoDtos.PaymentInfo payment = mercadoPagoClient.getPayment(paymentId);

        // 2. Solo seguimos si el pago está aprobado.
        if (!"approved".equals(payment.status())) {
            log.info("Pago {} recibido con estado '{}': no se procesa", paymentId, payment.status());
            return;
        }

        // 3. Evita registrar dos veces el mismo pago.
        String providerPaymentId = String.valueOf(payment.id());
        if (paymentRepository.existsByProviderPaymentId(providerPaymentId)) {
            return;
        }

        Integer saleId = parseSaleId(payment.externalReference());

        try {
            // TransactionTemplate abre una transacción: si algo falla dentro, se deshace TODO
            // (incluido el stock ya descontado). Equivale a prisma.$transaction de Node.
            transactionTemplate.executeWithoutResult(status -> confirmSale(saleId, payment, providerPaymentId));

        } catch (DataIntegrityViolationException ex) {
            // providerPaymentId es UNIQUE: si otro webhook simultáneo ya registró este pago,
            // el INSERT falla. No es un error real, simplemente lo ignoramos.
            log.info("El pago {} ya había sido registrado por otra notificación", providerPaymentId);
        }
    }

    private void confirmSale(Integer saleId, MercadoPagoDtos.PaymentInfo payment, String providerPaymentId) {
        // 4. Obtiene la venta con sus items.
        Sale sale = saleRepository.findByIdWithItems(saleId)
                .orElseThrow(() -> ApiException.notFound("Venta no encontrada"));

        if (sale.getStatus() == SaleStatus.PAID) {
            return;
        }

        // 5. El monto pagado tiene que coincidir con el total de la venta.
        // compareTo (y no equals) para que 1500 y 1500.00 se consideren iguales.
        if (payment.transactionAmount() == null || payment.transactionAmount().compareTo(sale.getTotal()) != 0) {
            throw ApiException.badRequest("El monto del pago no coincide con el total de la venta");
        }

        // 6a. Descuenta el stock de cada producto (solo si alcanza).
        for (SaleItem item : sale.getItems()) {
            int updatedRows = productRepository.decreaseStockIfAvailable(item.getProduct().getId(), item.getQuantity());
            if (updatedRows == 0) {
                throw ApiException.conflict("Stock insuficiente para completar la venta");
            }
        }

        // 6b. Marca la venta como pagada.
        sale.setStatus(SaleStatus.PAID);

        // 6c. Registra el pago. saveAndFlush fuerza el INSERT ahora para detectar duplicados enseguida.
        paymentRepository.saveAndFlush(new Payment(
                providerPaymentId,
                payment.transactionAmount(),
                payment.paymentMethodId(),
                sale
        ));
    }

    private static Integer parseSaleId(String externalReference) {
        try {
            return Integer.valueOf(externalReference);
        } catch (NumberFormatException | NullPointerException ex) {
            throw ApiException.notFound("Venta no encontrada");
        }
    }
}
