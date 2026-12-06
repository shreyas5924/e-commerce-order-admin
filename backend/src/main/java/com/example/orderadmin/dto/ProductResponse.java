/*
 * Purpose: Response DTO returned by Product API endpoints so the Product entity is never exposed directly.
 * Works with: service/ProductService.java and controller/ProductController.java.
 */
package com.example.orderadmin.dto;

import java.math.BigDecimal;

public class ProductResponse {

    private Long productId;
    private String sku;
    private String productName;
    private Long categoryId;
    private String categoryName;
    private BigDecimal unitPrice;
    private Integer stockQuantity;
    private String description;
    private boolean active;

    /**
     * Default constructor.
     */
    public ProductResponse() {
    }

    /**
     * Creates a ProductResponse with all fields copied from a Product entity and its Category.
     *
     * @param productId database primary key
     * @param sku unique product SKU
     * @param productName product display name
     * @param categoryId linked category ID
     * @param categoryName linked category name for display
     * @param unitPrice unit price with 2 decimal places
     * @param stockQuantity current stock count
     * @param description optional product description
     * @param active whether the product is active
     */
    public ProductResponse(
            Long productId,
            String sku,
            String productName,
            Long categoryId,
            String categoryName,
            BigDecimal unitPrice,
            Integer stockQuantity,
            String description,
            boolean active) {
        this.productId = productId;
        this.sku = sku;
        this.productName = productName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
        this.description = description;
        this.active = active;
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
     * Returns the parent category ID.
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the parent category ID.
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Returns the parent category name.
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Sets the parent category name.
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Returns the unit price.
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Sets the unit price.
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
     * Returns the product description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the product description.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns true if the product is active.
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets whether the product is active.
     */
    public void setActive(boolean active) {
        this.active = active;
    }
}
