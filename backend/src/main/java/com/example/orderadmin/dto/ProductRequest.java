/*
 * Purpose: Request DTO used when creating or updating a product via JSON.
 * Works with: controller/ProductController.java (@Valid) and service/ProductService.java.
 */
package com.example.orderadmin.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class ProductRequest {

    @NotBlank(message = "SKU is required")
    @Size(min = 3, max = 30, message = "SKU must be between 3 and 30 characters")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "SKU can contain only capital letters, digits, and '-'")
    private String sku;

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 150, message = "Product name must be between 2 and 150 characters")
    private String productName;

    @NotNull(message = "Category is required")
    private Long categoryId;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Unit price can have at most 2 decimal places")
    private BigDecimal unitPrice;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity must be 0 or more")
    private Integer stockQuantity;

    @Size(max = 500, message = "Description must be 500 characters or less")
    private String description;

    // Nullable so POST can default omitted values to true and PUT can keep the current active state.
    private Boolean active;

    /**
     * Default constructor used by Jackson when reading JSON input.
     */
    public ProductRequest() {
    }

    /**
     * Returns the product SKU.
     */
    public String getSku() {
        return sku;
    }

    /**
     * Sets the product SKU.
     */
    public void setSku(String sku) {
        this.sku = sku;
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
     * Returns the selected category ID.
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the selected category ID.
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Returns the product unit price.
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Sets the product unit price.
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    /**
     * Returns the stock quantity.
     */
    public Integer getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Sets the stock quantity.
     */
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /**
     * Returns the optional product description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the optional product description.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the active flag, or null if omitted from JSON.
     */
    public Boolean getActive() {
        return active;
    }

    /**
     * Sets the active flag from JSON.
     */
    public void setActive(Boolean active) {
        this.active = active;
    }
}
