/*
 * Purpose: Response DTO returned by Category API endpoints so entities are never exposed directly.
 * Works with: service/CategoryService.java (converts Category to CategoryResponse) and controller/CategoryController.java.
 */
package com.example.orderadmin.dto;

public class CategoryResponse {

    private Long categoryId;
    private String categoryName;
    private String description;
    private boolean active;

    /**
     * Default constructor.
     */
    public CategoryResponse() {
    }

    /**
     * Creates a CategoryResponse with all fields copied from a Category entity.
     *
     * @param categoryId database ID of the category
     * @param categoryName category name
     * @param description optional category description
     * @param active whether the category is active
     */
    public CategoryResponse(Long categoryId, String categoryName, String description, boolean active) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.active = active;
    }

    /**
     * Returns the category ID.
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the category ID.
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
     * Returns the category description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the category description.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns true if the category is active.
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets whether the category is active.
     */
    public void setActive(boolean active) {
        this.active = active;
    }
}
