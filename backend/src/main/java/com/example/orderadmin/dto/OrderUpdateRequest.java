/*
 * Purpose: Request DTO used when changing the customer of a DRAFT sales order.
 * Works with: controller/SalesOrderController.java (@Valid) and service/SalesOrderService.java.
 */
package com.example.orderadmin.dto;

import jakarta.validation.constraints.NotNull;

public class OrderUpdateRequest {

    @NotNull(message = "Customer is required")
    private Long customerId;

    /**
     * Default constructor used by Jackson when reading JSON.
     */
    public OrderUpdateRequest() {
    }

    /**
     * Returns the replacement customer ID.
     */
    public Long getCustomerId() {
        return customerId;
    }

    /**
     * Sets the replacement customer ID.
     */
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
}
