/*
 * Purpose: Request DTO used when changing the status of a sales order via PUT /api/orders/{id}/status.
 * Works with: entity/OrderStatus.java, controller/SalesOrderController.java (@Valid), and service/SalesOrderService.java.
 */
package com.example.orderadmin.dto;

import com.example.orderadmin.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public class OrderStatusRequest {

    @NotNull(message = "Order status is required")
    private OrderStatus status;

    /**
     * Default constructor used by Jackson when reading JSON.
     */
    public OrderStatusRequest() {
    }

    /**
     * Returns the target order status.
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Sets the target order status.
     */
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
