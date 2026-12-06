/*
 * Purpose: Request DTO used when creating or updating a category via JSON.
 * Works with: controller/CategoryController.java (@Valid) and service/CategoryService.java.
 */
package com.example.orderadmin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 100, message = "Category name must be between 2 and 100 characters")
    private String categoryName;

    @Size(max = 255, message = "Description must be 255 characters or less")
    private String description;

    // Nullable so POST can default omitted values to true and PUT can keep the existing value.
    private Boolean active;

    /**
     * Default constructor used by Jackson when reading incoming JSON.
     */
    public CategoryRequest() {
    }

    /**
     * Returns the submitted category name.
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Sets the category name from the request JSON.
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
     * Returns the active flag (may be null if omitted from JSON).
     */
    public Boolean getActive() {
        return active;
    }

    /**
     * Sets the active flag from the request JSON.
     */
    public void setActive(Boolean active) {
        this.active = active;
    }
}
