/*
 * Purpose: JPA entity representing the 'product' table in MySQL.
 * Works with: entity/Category.java, repository/ProductRepository.java, service/ProductService.java, and database/schema.sql.
 */
package com.example.orderadmin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

// @Entity maps this Java class to a relational database table.
// @Table connects it to the 'product' table defined in database/schema.sql.
@Entity
@Table(name = "product")
public class Product {

    // @Id and @GeneratedValue let MySQL AUTO_INCREMENT generate product_id.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "sku", nullable = false, unique = true, length = 30)
    private String sku;

    @Column(name = "product_name", nullable = false, length = 150)
    private String productName;

    // @ManyToOne links many products to one Category using the category_id foreign key column.
    // FetchType.LAZY loads the Category only when accessed inside a @Transactional service method.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    /**
     * Default no-argument constructor required by JPA/Hibernate.
     */
    public Product() {
    }

    /**
     * Creates a Product with all required catalogue and inventory fields.
     *
     * @param sku unique uppercase product code
     * @param productName display name of the product
     * @param category parent Category entity
     * @param unitPrice selling price with 2 decimals
     * @param stockQuantity available inventory count
     * @param description optional product description
     * @param active whether staff can add this product to orders
     */
    public Product(
            String sku,
            String productName,
            Category category,
            BigDecimal unitPrice,
            Integer stockQuantity,
            String description,
            boolean active) {
        this.sku = sku;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
        this.description = description;
        this.active = active;
    }

    /**
     * Returns the product primary key.
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Sets the product primary key.
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Returns the unique SKU code.
     */
    public String getSku() {
        return sku;
    }

    /**
     * Sets the unique SKU code.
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
     * Returns the category this product belongs to.
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Sets the category this product belongs to.
     */
    public void setCategory(Category category) {
        this.category = category;
    }

    /**
     * Returns the current unit price.
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Sets the current unit price.
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    /**
     * Returns the available stock quantity.
     */
    public Integer getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Sets the available stock quantity.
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
     * Returns true if the product is active.
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Updates whether the product is active.
     */
    public void setActive(boolean active) {
        this.active = active;
    }
}
