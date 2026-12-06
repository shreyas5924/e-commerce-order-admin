/*
 * Purpose: Request DTO used when updating the quantity of an existing order item via PUT /api/order-items/{id}.
 * Works with: controller/OrderItemController.java (@Valid) and service/OrderItemService.java.
 */
package com.example.orderadmin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class OrderItemUpdateRequest {

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    /**
     * Default constructor used by Jackson when reading JSON.
     */
    public OrderItemUpdateRequest() {
    }

    /**
     * Returns the updated quantity.
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the updated quantity.
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
