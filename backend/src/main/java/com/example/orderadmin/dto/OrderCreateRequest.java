/*
 * Purpose: Request DTO used when creating a new sales order with one or more item lines.
 * Works with: controller/SalesOrderController.java (@Valid), dto/OrderLineRequest.java, and service/SalesOrderService.java.
 */
package com.example.orderadmin.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class OrderCreateRequest {

    @NotNull(message = "Customer is required")
    private Long customerId;

    // @Valid validates each OrderLineRequest element inside the list.
    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    private List<OrderLineRequest> items = new ArrayList<>();

    /**
     * Default constructor used by Jackson when reading JSON.
     */
    public OrderCreateRequest() {
    }

    /**
     * Returns the selected customer ID.
     */
    public Long getCustomerId() {
        return customerId;
    }

    /**
     * Sets the selected customer ID.
     */
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    /**
     * Returns the requested order item lines.
     */
    public List<OrderLineRequest> getItems() {
        return items;
    }

    /**
     * Sets the requested order item lines.
     */
    public void setItems(List<OrderLineRequest> items) {
        this.items = items;
    }
}
