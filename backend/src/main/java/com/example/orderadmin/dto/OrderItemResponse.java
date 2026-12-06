/*
 * Purpose: Response DTO representing one order line item returned inside OrderResponse or /api/order-items endpoints.
 * Works with: service/SalesOrderService.java, service/OrderItemService.java, and dto/OrderResponse.java.
 */
package com.example.orderadmin.dto;

import java.math.BigDecimal;

public class OrderItemResponse {

    private Long orderItemId;
    private Long orderId;
    private Long productId;
    private String productSku;
    private String productName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;

    /**
     * Default constructor.
     */
    public OrderItemResponse() {
    }

    /**
     * Creates an OrderItemResponse with all line details copied from an OrderItem entity.
     */
    public OrderItemResponse(
            Long orderItemId,
            Long orderId,
            Long productId,
            String productSku,
            String productName,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.productId = productId;
        this.productSku = productSku;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    /**
     * Returns the order item ID.
     */
    public Long getOrderItemId() {
        return orderItemId;
    }

    /**
     * Sets the order item ID.
     */
    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    /**
     * Returns the parent order ID.
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the parent order ID.
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Returns the product ID.
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Sets the product ID.
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Returns the product SKU.
     */
    public String getProductSku() {
        return productSku;
    }

    /**
     * Sets the product SKU.
     */
    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    /**
     * Returns the product name.
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Sets the product name.
     */
    public void setProductName(String productName) {
        this.productName = productName;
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
     * Returns the captured unit price.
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
     * Returns the calculated line total.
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
