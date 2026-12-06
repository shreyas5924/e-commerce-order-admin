/*
 * Purpose: JPA entity representing the 'order_item' table in MySQL.
 * Works with: entity/SalesOrder.java, entity/Product.java, repository/OrderItemRepository.java, and database/schema.sql.
 */
package com.example.orderadmin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;

// @Entity maps this class to the 'order_item' table; the unique constraint prevents duplicate products in one order.
@Entity
@Table(
        name = "order_item",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_order_item_order_product",
                columnNames = {"order_id", "product_id"}
        )
)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Long orderItemId;

    // @ManyToOne links each order item back to its parent SalesOrder.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private SalesOrder salesOrder;

    // @ManyToOne links each order item to the ordered Product.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    // Stored on the order item so future product price edits never alter old orders.
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "line_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    /**
     * Default no-argument constructor required by JPA/Hibernate.
     */
    public OrderItem() {
    }

    /**
     * Creates an OrderItem with its product, quantity, copied unit price, and line total.
     */
    public OrderItem(Product product, Integer quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    /**
     * Returns the order item primary key.
     */
    public Long getOrderItemId() {
        return orderItemId;
    }

    /**
     * Sets the order item primary key.
     */
    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    /**
     * Returns the parent sales order.
     */
    public SalesOrder getSalesOrder() {
        return salesOrder;
    }

    /**
     * Sets the parent sales order.
     */
    public void setSalesOrder(SalesOrder salesOrder) {
        this.salesOrder = salesOrder;
    }

    /**
     * Returns the ordered product.
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Sets the ordered product.
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Returns the ordered quantity.
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the ordered quantity.
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * Returns the unit price captured when this item was added.
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Sets the captured unit price.
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    /**
     * Returns the calculated line total (unitPrice * quantity).
     */
    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    /**
     * Sets the calculated line total.
     */
    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }
}
