/*
 * Purpose: Request DTO used when adding a new line item to an existing DRAFT order via POST /api/order-items.
 * Works with: controller/OrderItemController.java (@Valid) and service/OrderItemService.java.
 */
package com.example.orderadmin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class OrderItemCreateRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "Product is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    /**
     * Default constructor used by Jackson when reading JSON.
     */
    public OrderItemCreateRequest() {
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
     * Returns the product ID to add.
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Sets the product ID to add.
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Returns the requested quantity.
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the requested quantity.
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
