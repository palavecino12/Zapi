package com.zapi.backend.sales;

import com.zapi.backend.products.Product;
import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Cada registro es un producto del carrito dentro de una venta.
 * Guarda el precio que tenía el producto en el momento de la compra (priceAtSale),
 * así el historial no cambia aunque después se edite el precio del producto.
 * Tabla `SaleItem`.
 */
@Entity
@Table(name = "SaleItem")
public class SaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceAtSale;

    // Muchos items pertenecen a una venta -> columna FK `saleId`.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "saleId", nullable = false)
    private Sale sale;

    // Muchos items apuntan a un producto -> columna FK `productId`.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "productId", nullable = false)
    private Product product;

    public SaleItem() {
    }

    public SaleItem(Product product, Integer quantity, BigDecimal priceAtSale) {
        this.product = product;
        this.quantity = quantity;
        this.priceAtSale = priceAtSale;
    }

    public Integer getId() {
        return id;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPriceAtSale() {
        return priceAtSale;
    }

    public void setPriceAtSale(BigDecimal priceAtSale) {
        this.priceAtSale = priceAtSale;
    }

    public Sale getSale() {
        return sale;
    }

    public void setSale(Sale sale) {
        this.sale = sale;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
