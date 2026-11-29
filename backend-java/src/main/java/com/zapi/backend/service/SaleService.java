package com.zapi.backend.service;

import com.zapi.backend.config.AppProperties;
import com.zapi.backend.dto.sale.CheckoutRequest;
import com.zapi.backend.dto.sale.SalesHistoryResponse;
import com.zapi.backend.dto.sale.SalesStatisticsResponse;
import com.zapi.backend.dto.statistics.TopProductDTO;
import com.zapi.backend.entity.Payment;
import com.zapi.backend.entity.Product;
import com.zapi.backend.entity.Sale;
import com.zapi.backend.entity.SaleItem;
import com.zapi.backend.entity.SaleStatus;
import com.zapi.backend.exception.ApiException;
import com.zapi.backend.integration.mercadopago.MercadoPagoClient;
import com.zapi.backend.integration.mercadopago.MercadoPagoDtos;
import com.zapi.backend.repository.ProductRepository;
import com.zapi.backend.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Ventas: inicio de la compra (checkout), historial y estadísticas generales.
 * Equivale a modules/sales/service.ts de Node.
 */
@Service
public class SaleService {

    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;
    private final MercadoPagoClient mercadoPagoClient;
    private final AppProperties properties;
    private final BusinessTime businessTime;

    public SaleService(ProductRepository productRepository,
                       SaleRepository saleRepository,
                       MercadoPagoClient mercadoPagoClient,
                       AppProperties properties,
                       BusinessTime businessTime) {
        this.productRepository = productRepository;
        this.saleRepository = saleRepository;
        this.mercadoPagoClient = mercadoPagoClient;
        this.properties = properties;
        this.businessTime = businessTime;
    }

    // ===================== CHECKOUT =====================

    /**
     * Comienza una compra (POST /api/sales/checkout) y devuelve la URL de pago de Mercado Pago.
     *
     * Pasos:
     *  1. Busca los productos del carrito y valida que existan y estén activos.
     *  2. Valida que haya stock suficiente (el stock todavía NO se descuenta).
     *  3. Calcula el total con los precios de la base (nunca con precios enviados por el cliente).
     *  4. Guarda la venta en estado PENDING con sus items (priceAtSale).
     *  5. Crea la preferencia en Mercado Pago con external_reference = id de la venta.
     *
     * El stock se descuenta recién cuando Mercado Pago confirma el pago (ver PaymentService).
     */
    public String createCheckout(List<CheckoutRequest.CartItem> cart) {
        // El mismo producto no debería venir dos veces: el carrito del frontend agrupa cantidades.
        Set<Integer> ids = new HashSet<>();
        for (CheckoutRequest.CartItem item : cart) {
            if (!ids.add(item.productId())) {
                throw ApiException.badRequest("El carrito tiene productos repetidos");
            }
        }

        // 1. Busca los productos por id (solo activos) y verifica que existan todos.
        List<Product> products = productRepository.findByIdInAndIsActiveTrue(ids);
        if (products.size() != cart.size()) {
            throw ApiException.notFound("Uno o más productos no existen");
        }
        Map<Integer, Product> productsById = products.stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        // 2. Valida el stock de los productos.
        validateStock(cart, productsById);

        // 3 y 4. Calcula el total y crea la venta con sus items.
        Sale sale = createPendingSale(cart, productsById);

        // 5. Crea la preferencia de Mercado Pago.
        List<MercadoPagoDtos.Item> mercadoPagoItems = cart.stream()
                .map(item -> {
                    Product product = productsById.get(item.productId());
                    return new MercadoPagoDtos.Item(
                            String.valueOf(product.getId()),
                            product.getName(),
                            item.quantity(),
                            product.getPrice(),
                            "ARS"
                    );
                })
                .toList();

        MercadoPagoDtos.PreferenceRequest preference = new MercadoPagoDtos.PreferenceRequest(
                mercadoPagoItems,
                // Relaciona la operación de Mercado Pago con nuestra venta.
                String.valueOf(sale.getId()),
                new MercadoPagoDtos.BackUrls(
                        joinUrl(properties.frontendUrl(), "/success"),
                        joinUrl(properties.frontendUrl(), "/error"),
                        joinUrl(properties.frontendUrl(), "/loading")
                ),
                "approved",
                // Mercado Pago enviará las notificaciones del pago a este endpoint.
                isBlank(properties.backendUrl()) ? null : joinUrl(properties.backendUrl(), "/api/payments/webhook")
        );

        return mercadoPagoClient.createPreference(preference).initPoint();
    }

    /** Valida que cada producto tenga stock suficiente para la cantidad pedida. */
    void validateStock(List<CheckoutRequest.CartItem> cart, Map<Integer, Product> productsById) {
        for (CheckoutRequest.CartItem item : cart) {
            Product product = productsById.get(item.productId());

            if (product == null) {
                throw ApiException.notFound("Producto inexistente");
            }
            if (product.getStock() < item.quantity()) {
                throw ApiException.conflict("Stock insuficiente para " + product.getName() + ".");
            }
        }
    }

    /**
     * Crea la venta PENDING con un SaleItem por producto. Como Sale tiene cascade PERSIST sobre items,
     * un solo save() inserta la venta y todos sus items dentro de la misma transacción.
     */
    private Sale createPendingSale(List<CheckoutRequest.CartItem> cart, Map<Integer, Product> productsById) {
        BigDecimal total = BigDecimal.ZERO;
        Sale sale = new Sale(BigDecimal.ZERO);

        for (CheckoutRequest.CartItem item : cart) {
            Product product = productsById.get(item.productId());
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(item.quantity()));
            total = total.add(subtotal);

            // priceAtSale conserva el precio actual aunque después se modifique el producto.
            sale.addItem(new SaleItem(product, item.quantity(), product.getPrice()));
        }

        sale.setTotal(total);
        return saleRepository.save(sale);
    }

    // ===================== HISTORIAL =====================

    /**
     * Historial de ventas pagadas agrupado por día de pago (hora de Argentina) -> GET /api/sales/history
     * Los días quedan ordenados del más reciente al más antiguo.
     */
    @Transactional(readOnly = true)
    public SalesHistoryResponse getSalesHistory() {
        List<Sale> sales = saleRepository.findPaidSalesHistory();

        // LinkedHashMap conserva el orden de inserción (las ventas ya vienen ordenadas por fecha de pago desc).
        Map<LocalDate, List<Sale>> salesByDay = new LinkedHashMap<>();
        for (Sale sale : sales) {
            Payment payment = sale.getPayment();
            if (payment == null) {
                continue;
            }
            LocalDate day = businessTime.toBusinessDate(payment.getCreatedAt());
            salesByDay.computeIfAbsent(day, key -> new ArrayList<>()).add(sale);
        }

        List<SalesHistoryResponse.Day> history = salesByDay.entrySet().stream()
                .map(entry -> {
                    List<Sale> daySales = entry.getValue();
                    BigDecimal totalAmount = daySales.stream()
                            .map(Sale::getTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new SalesHistoryResponse.Day(
                            entry.getKey().toString(),
                            daySales.size(),
                            totalAmount,
                            daySales.stream().map(SaleService::toHistoryDto).toList()
                    );
                })
                .toList();

        return new SalesHistoryResponse(history);
    }

    private static SalesHistoryResponse.SaleDTO toHistoryDto(Sale sale) {
        Payment payment = sale.getPayment();

        List<SalesHistoryResponse.ItemDTO> items = sale.getItems().stream()
                .map(item -> new SalesHistoryResponse.ItemDTO(
                        item.getId(),
                        item.getQuantity(),
                        item.getPriceAtSale(),
                        item.getProduct().getId(),
                        new SalesHistoryResponse.ProductDTO(
                                item.getProduct().getId(),
                                item.getProduct().getCode(),
                                item.getProduct().getName(),
                                item.getProduct().getCategory()
                        )
                ))
                .toList();

        return new SalesHistoryResponse.SaleDTO(
                sale.getId(),
                sale.getTotal(),
                sale.getStatus(),
                sale.getCreatedAt().toInstant(ZoneOffset.UTC),
                items,
                new SalesHistoryResponse.PaymentDTO(
                        payment.getId(),
                        payment.getProviderPaymentId(),
                        payment.getAmount(),
                        payment.getPaymentMethod(),
                        payment.getCreatedAt().toInstant(ZoneOffset.UTC)
                )
        );
    }

    // ===================== ESTADÍSTICAS GENERALES (heredadas de Node) =====================

    /**
     * GET /api/sales/statistics: totales históricos, ingresos por día y top 10 de productos.
     * Se conserva por compatibilidad con el backend Node.js; el panel usa /api/statistics/*.
     */
    @Transactional(readOnly = true)
    public SalesStatisticsResponse getStatistics() {
        List<Sale> sales = saleRepository.findAllWithItemsByStatus(SaleStatus.PAID);

        BigDecimal totalRevenue = sales.stream()
                .map(Sale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Ingresos por día (TreeMap ordena las fechas de menor a mayor).
        Map<LocalDate, BigDecimal> revenueByDay = new TreeMap<>();
        // Unidades vendidas por nombre de producto.
        Map<String, Long> quantityByProduct = new HashMap<>();

        for (Sale sale : sales) {
            LocalDate day = businessTime.toBusinessDate(sale.getCreatedAt());
            revenueByDay.merge(day, sale.getTotal(), BigDecimal::add);

            for (SaleItem item : sale.getItems()) {
                quantityByProduct.merge(item.getProduct().getName(), item.getQuantity().longValue(), Long::sum);
            }
        }

        List<SalesStatisticsResponse.DayRevenue> days = revenueByDay.entrySet().stream()
                .map(entry -> new SalesStatisticsResponse.DayRevenue(entry.getKey().toString(), entry.getValue()))
                .toList();

        List<TopProductDTO> topProducts = quantityByProduct.entrySet().stream()
                .map(entry -> new TopProductDTO(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(TopProductDTO::quantity).reversed())
                .limit(10)
                .toList();

        return new SalesStatisticsResponse(sales.size(), totalRevenue, days, topProducts);
    }

    // ===================== UTILIDADES =====================

    private static String joinUrl(String base, String path) {
        String cleanBase = base == null ? "" : base.trim();
        if (cleanBase.endsWith("/")) {
            cleanBase = cleanBase.substring(0, cleanBase.length() - 1);
        }
        return cleanBase + path;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
