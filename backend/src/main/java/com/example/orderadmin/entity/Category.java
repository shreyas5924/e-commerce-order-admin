/*
 * Purpose: JPA entity representing the 'category' table in MySQL.
 * Works with: repository/CategoryRepository.java, service/CategoryService.java, and database/schema.sql (category table).
 */
package com.example.orderadmin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// @Entity marks this plain Java class as a database-mapped JPA entity.
@Entity
// @Table links this entity to the exact 'category' table created by database/schema.sql.
@Table(name = "category")
public class Category {

    // @Id marks the primary key column, and @GeneratedValue lets MySQL AUTO_INCREMENT assign it.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    // @Column maps the Java field to its exact database column name and constraints.
    @Column(name = "category_name", nullable = false, unique = true, length = 100)
    private String categoryName;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    /**
     * Default no-argument constructor required by JPA/Hibernate to instantiate rows from MySQL.
     */
    public Category() {
    }

    /**
     * Creates a Category with its name, description, and active flag.
     *
     * @param categoryName unique name of the category
     * @param description optional short description
     * @param active whether the category can accept new products
     */
    public Category(String categoryName, String description, boolean active) {
        this.categoryName = categoryName;
        this.description = description;
        this.active = active;
    }

    /**
     * Returns the auto-generated primary key of this category.
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the primary key of this category.
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Returns the category name.
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Sets the category name.
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Returns the optional category description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the optional category description.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns true if the category is active, or false if deactivated.
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Updates whether the category is active.
     */
    public void setActive(boolean active) {
        this.active = active;
    }
}
