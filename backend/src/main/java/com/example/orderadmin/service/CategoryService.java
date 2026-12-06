/*
 * Purpose: Business rules and database coordination for categories (list, search, view, create, update, deactivate, delete).
 * Works with: repository/CategoryRepository.java, controller/CategoryController.java, and exception classes.
 */
package com.example.orderadmin.service;

import com.example.orderadmin.dto.CategoryRequest;
import com.example.orderadmin.dto.CategoryResponse;
import com.example.orderadmin.entity.Category;
import com.example.orderadmin.exception.BusinessRuleException;
import com.example.orderadmin.exception.ResourceNotFoundException;
import com.example.orderadmin.repository.CategoryRepository;
import com.example.orderadmin.repository.ProductRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Service marks this class as a Spring service bean holding category business rules.
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    /**
     * Injects CategoryRepository and ProductRepository through the constructor.
     *
     * @param categoryRepository repository reading and writing the category table
     * @param productRepository repository used to check whether a category has products before deletion
     */
    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    /**
     * Lists all categories, or filters them by name when a non-blank search string is provided.
     *
     * @param search optional partial category name
     * @return list of matching CategoryResponse DTOs sorted by name
     */
    // @Transactional(readOnly = true) keeps the JPA session open while reading data without modifying rows.
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories(String search) {
        List<Category> categories;
        if (search != null && !search.trim().isEmpty()) {
            categories = categoryRepository.findByCategoryNameContainingIgnoreCaseOrderByCategoryNameAsc(search.trim());
        } else {
            categories = categoryRepository.findAllByOrderByCategoryNameAsc();
        }

        List<CategoryResponse> responses = new ArrayList<>();
        for (int i = 0; i < categories.size(); i++) {
            responses.add(toResponse(categories.get(i)));
        }
        return responses;
    }

    /**
     * Finds one category by ID, or throws 404 if no row exists.
     *
     * @param categoryId primary key of the category
     * @return CategoryResponse DTO
     */
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {
        Category category = findCategoryOrThrow(categoryId);
        return toResponse(category);
    }

    /**
     * Creates a new category after verifying that its name is valid and unique.
     * If active is omitted, defaults to true.
     *
     * @param request validated category details from the API caller
     * @return saved CategoryResponse DTO with its generated ID
     */
    // @Transactional ensures the write commits cleanly or rolls back on failure.
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String trimmedName = normalizeName(request.getCategoryName());

        // Enforce unique category names before saving to return a clear 409 conflict message.
        if (categoryRepository.existsByCategoryNameIgnoreCase(trimmedName)) {
            throw new BusinessRuleException("Category name '" + trimmedName + "' already exists");
        }

        boolean isActive = request.getActive() != null ? request.getActive() : true;
        String trimmedDescription = normalizeDescription(request.getDescription());

        Category category = new Category(trimmedName, trimmedDescription, isActive);
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    /**
     * Updates an existing category's name, description, or active status (used for deactivation too).
     * If active is omitted in PUT, keeps the category's current active flag.
     *
     * @param categoryId ID of the category to update
     * @param request new field values
     * @return updated CategoryResponse DTO
     */
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {
        Category existing = findCategoryOrThrow(categoryId);
        String trimmedName = normalizeName(request.getCategoryName());

        // Allow saving the same name on this category, but reject names belonging to a different category.
        if (categoryRepository.existsByCategoryNameIgnoreCaseAndCategoryIdNot(trimmedName, categoryId)) {
            throw new BusinessRuleException("Category name '" + trimmedName + "' already exists");
        }

        existing.setCategoryName(trimmedName);
        existing.setDescription(normalizeDescription(request.getDescription()));
        if (request.getActive() != null) {
            existing.setActive(request.getActive());
        }

        Category saved = categoryRepository.save(existing);
        return toResponse(saved);
    }

    /**
     * Deletes a category by ID only when no products reference it (FR-CAT-3).
     *
     * @param categoryId ID of the category to delete
     */
    @Transactional
    public void deleteCategory(Long categoryId) {
        Category existing = findCategoryOrThrow(categoryId);
        if (productRepository.existsByCategoryCategoryId(categoryId)) {
            throw new BusinessRuleException("Category cannot be deleted because it has products");
        }
        categoryRepository.delete(existing);
        categoryRepository.flush();
    }

    /**
     * Looks up a Category entity by ID or throws ResourceNotFoundException (404).
     *
     * @param categoryId category primary key
     * @return matching Category entity
     */
    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    /**
     * Trims categoryName and checks that trimmed text still meets the 2-100 character rule.
     *
     * @param rawName input category name
     * @return trimmed category name
     */
    private String normalizeName(String rawName) {
        String trimmed = rawName != null ? rawName.trim() : "";
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException("Category name must be between 2 and 100 characters");
        }
        return trimmed;
    }

    /**
     * Trims optional description text or returns null if empty.
     *
     * @param rawDescription input description
     * @return trimmed description or null
     */
    private String normalizeDescription(String rawDescription) {
        if (rawDescription == null) {
            return null;
        }
        String trimmed = rawDescription.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * Converts a Category JPA entity into a CategoryResponse DTO.
     *
     * @param category entity loaded from MySQL
     * @return response DTO safe to send over JSON
     */
    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getCategoryId(),
                category.getCategoryName(),
                category.getDescription(),
                category.isActive()
        );
    }
}
