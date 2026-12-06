/*
 * Purpose: Response DTO representing a sales order, its customer summary, totals, status timestamps, and line items.
 * Works with: service/SalesOrderService.java, controller/SalesOrderController.java, and dto/OrderItemResponse.java.
 */
package com.example.orderadmin.dto;

import com.example.orderadmin.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderResponse {

    private Long orderId;
    private String orderNumber;
    private Long customerId;
    private String customerCode;
    private String customerName;
    private LocalDateTime orderDate;
    private OrderStatus orderStatus;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal grandTotal;
    private LocalDateTime confirmedAt;
    private LocalDateTime fulfilledAt;
    private LocalDateTime cancelledAt;
    private List<OrderItemResponse> items = new ArrayList<>();

    /**
     * Default constructor.
     */
    public OrderResponse() {
    }

    /**
     * Creates an OrderResponse with all order headers, totals, timestamps, and line items.
     */
    public OrderResponse(
            Long orderId,
            String orderNumber,
            Long customerId,
            String customerCode,
            String customerName,
            LocalDateTime orderDate,
            OrderStatus orderStatus,
            BigDecimal subtotal,
            BigDecimal taxAmount,
            BigDecimal grandTotal,
            LocalDateTime confirmedAt,
            LocalDateTime fulfilledAt,
            LocalDateTime cancelledAt,
            List<OrderItemResponse> items) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.customerId = customerId;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.grandTotal = grandTotal;
        this.confirmedAt = confirmedAt;
        this.fulfilledAt = fulfilledAt;
        this.cancelledAt = cancelledAt;
        this.items = items;
    }

    /**
     * Returns the order ID.
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the order ID.
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Returns the order number.
     */
    public String getOrderNumber() {
        return orderNumber;
    }

    /**
     * Sets the order number.
     */
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    /**
     * Returns the customer ID.
     */
    public Long getCustomerId() {
        return customerId;
    }

    /**
     * Sets the customer ID.
     */
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    /**
     * Returns the customer code.
     */
    public String getCustomerCode() {
        return customerCode;
    }

    /**
     * Sets the customer code.
     */
    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    /**
     * Returns the customer full name.
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Sets the customer full name.
     */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /**
     * Returns the order creation timestamp.
     */
    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    /**
     * Sets the order creation timestamp.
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
     * Returns the tax amount.
     */
    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    /**
     * Sets the tax amount.
     */
    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    /**
     * Returns the grand total.
     */
    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    /**
     * Sets the grand total.
     */
    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }

    /**
     * Returns the confirmation timestamp.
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
     * Returns the fulfilment timestamp.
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
     * Returns the cancellation timestamp.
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
     * Returns the list of order line items.
     */
    public List<OrderItemResponse> getItems() {
        return items;
    }

    /**
     * Sets the list of order line items.
     */
    public void setItems(List<OrderItemResponse> items) {
        this.items = items;
    }
}
