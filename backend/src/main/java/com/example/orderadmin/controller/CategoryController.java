/*
 * Purpose: REST controller exposing CRUD and search endpoints for categories.
 * Works with: service/CategoryService.java, dto/CategoryRequest.java, dto/CategoryResponse.java, and exception/GlobalExceptionHandler.java.
 */
package com.example.orderadmin.controller;

import com.example.orderadmin.dto.CategoryRequest;
import com.example.orderadmin.dto.CategoryResponse;
import com.example.orderadmin.service.CategoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// @RestController marks this class as a web controller whose return values are written directly as JSON.
// @RequestMapping sets the common "/api/categories" base path for all endpoints in this controller.
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Injects CategoryService via constructor injection so Spring supplies the service bean at startup.
     *
     * @param categoryService service handling category business logic and DTO conversion
     */
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Lists all categories, or filters categories by name when a search query is given.
     * Request comes from: Angular category-list page -> CategoryService.getCategories() (or Postman)
     * API: GET /api/categories?search=
     * Calls next: CategoryService.getAllCategories()
     * Returns: 200 OK with a list of CategoryResponse objects (empty list if none match);
     *          returns 500 if an unexpected server error occurs.
     *
     * @param search optional partial category name from the query string
     * @return HTTP 200 response containing the matching categories
     */
    // @GetMapping maps HTTP GET requests on "/api/categories" to this method.
    // @RequestParam(required = false) reads the optional "?search=" query parameter.
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories(
            @RequestParam(required = false) String search) {
        List<CategoryResponse> categories = categoryService.getAllCategories(search);
        return ResponseEntity.ok(categories);
    }

    /**
     * Fetches one category by its ID.
     * Request comes from: Angular category-detail or category-form page -> CategoryService.getCategoryById() (or Postman)
     * API: GET /api/categories/{id}
     * Calls next: CategoryService.getCategoryById()
     * Returns: 200 OK with the matching CategoryResponse on success;
     *          404 Not Found if no category exists with that ID, or 400 Bad Request if the ID is not a valid number.
     *
     * @param id category primary key taken from the URL path
     * @return HTTP 200 response containing the requested category
     */
    // @PathVariable binds the "{id}" segment from the URL path to the method parameter.
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {
        CategoryResponse category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(category);
    }

    /**
     * Creates a new category from validated JSON input.
     * Request comes from: Angular category-form page -> CategoryService.createCategory() (or Postman)
     * API: POST /api/categories
     * Calls next: CategoryService.createCategory()
     * Returns: 201 Created with the saved CategoryResponse on success;
     *          400 Bad Request if validation fails, or 409 Conflict if the category name already exists.
     *
     * @param request validated category details from the request body
     * @return HTTP 201 response containing the newly created category
     */
    // @PostMapping maps HTTP POST requests on "/api/categories" to this method.
    // @Valid runs the validation annotations on CategoryRequest before the method executes.
    // @RequestBody reads the JSON request body into a CategoryRequest object.
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse created = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Updates an existing category's name, description, or active status (also used to deactivate it).
     * Request comes from: Angular category-form or category-list page -> CategoryService.updateCategory() (or Postman)
     * API: PUT /api/categories/{id}
     * Calls next: CategoryService.updateCategory()
     * Returns: 200 OK with the updated CategoryResponse on success;
     *          400 Bad Request if validation fails, 404 Not Found if the ID does not exist,
     *          or 409 Conflict if the new name belongs to another category.
     *
     * @param id category primary key from the URL path
     * @param request validated category fields from the JSON body
     * @return HTTP 200 response containing the updated category
     */
    // @PutMapping maps HTTP PUT requests on "/api/categories/{id}" to this method.
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        CategoryResponse updated = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * Deletes a category by ID when it has no products linked to it.
     * Request comes from: Angular category-list or category-detail page -> CategoryService.deleteCategory() (or Postman)
     * API: DELETE /api/categories/{id}
     * Calls next: CategoryService.deleteCategory()
     * Returns: 204 No Content on success;
     *          404 Not Found if the ID does not exist, or 409 Conflict if products still use this category.
     *
     * @param id category primary key from the URL path
     * @return HTTP 204 response with an empty body
     */
    // @DeleteMapping maps HTTP DELETE requests on "/api/categories/{id}" to this method.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
