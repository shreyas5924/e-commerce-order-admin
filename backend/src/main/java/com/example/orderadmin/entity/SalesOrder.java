/*
 * Purpose: JPA entity representing the 'sales_order' table in MySQL.
 * Works with: entity/Customer.java, entity/OrderItem.java, entity/OrderStatus.java, repository/SalesOrderRepository.java, and service/SalesOrderService.java.
 */
package com.example.orderadmin.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// @Entity maps this class to the 'sales_order' table in MySQL.
@Entity
@Table(name = "sales_order")
public class SalesOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "order_number", nullable = false, unique = true, length = 30)
    private String orderNumber;

    // @ManyToOne links many orders to one Customer via the customer_id foreign key.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    // @Enumerated(EnumType.STRING) stores the enum name ('DRAFT', 'CONFIRMED', etc.) instead of a number.
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    private OrderStatus orderStatus = OrderStatus.DRAFT;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "tax_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "grand_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal grandTotal = BigDecimal.ZERO;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "fulfilled_at")
    private LocalDateTime fulfilledAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    // @OneToMany links this order to its OrderItem lines; CascadeType.ALL + orphanRemoval saves and removes items with the order.
    @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderItemId ASC")
    private List<OrderItem> items = new ArrayList<>();

    /**
     * Default no-argument constructor required by JPA/Hibernate.
     */
    public SalesOrder() {
    }

    /**
     * Attaches an OrderItem to this order and sets both sides of the relationship.
     *
     * @param item order line item to add
     */
    public void addItem(OrderItem item) {
        items.add(item);
        item.setSalesOrder(this);
    }

    /**
     * Removes an OrderItem from this order and clears its parent reference.
     *
     * @param item order line item to remove
     */
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setSalesOrder(null);
    }

    /**
     * Returns the order primary key.
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the order primary key.
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Returns the generated order number.
     */
    public String getOrderNumber() {
        return orderNumber;
    }

    /**
     * Sets the generated order number.
     */
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    /**
     * Returns the customer who placed this order.
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Sets the customer for this order.
     */
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    /**
     * Returns the creation timestamp of the order.
     */
    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    /**
     * Sets the creation timestamp of the order.
     */
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    /**
     * Returns the current order status.
     */
    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    /**
     * Sets the current order status.
     */
    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    /**
     * Returns the pre-tax subtotal.
     */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /**
     * Sets the pre-tax subtotal.
     */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    /**
     * Returns the calculated tax amount.
     */
    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    /**
     * Sets the calculated tax amount.
     */
    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    /**
     * Returns the final grand total (subtotal + taxAmount).
     */
    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    /**
     * Sets the final grand total.
     */
    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }

    /**
     * Returns when the order was confirmed, or null if not confirmed.
     */
    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    /**
     * Sets the confirmation timestamp.
     */
    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    /**
     * Returns when the order was fulfilled, or null if not fulfilled.
     */
    public LocalDateTime getFulfilledAt() {
        return fulfilledAt;
    }

    /**
     * Sets the fulfilment timestamp.
     */
    public void setFulfilledAt(LocalDateTime fulfilledAt) {
        this.fulfilledAt = fulfilledAt;
    }

    /**
     * Returns when the order was cancelled, or null if not cancelled.
     */
    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    /**
     * Sets the cancellation timestamp.
     */
    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    /**
     * Returns the list of line items in this order.
     */
    public List<OrderItem> getItems() {
        return items;
    }

    /**
     * Sets the list of line items in this order.
     */
    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}
