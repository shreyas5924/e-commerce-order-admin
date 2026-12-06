/*
 * Purpose: Request DTO representing one product-and-quantity line inside OrderCreateRequest.
 * Works with: dto/OrderCreateRequest.java (@Valid) and service/SalesOrderService.java.
 */
package com.example.orderadmin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class OrderLineRequest {

    @NotNull(message = "Product is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    /**
     * Default constructor used by Jackson when reading JSON.
     */
    public OrderLineRequest() {
    }

    /**
     * Returns the selected product ID.
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Sets the selected product ID.
     */
    public void setProductId(Long productId) {
        this.productId = productId;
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
}
