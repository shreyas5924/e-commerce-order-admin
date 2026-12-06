/*
 * Purpose: REST controller exposing CRUD, search, and category-filter endpoints for products.
 * Works with: service/ProductService.java, dto/ProductRequest.java, dto/ProductResponse.java, and exception/GlobalExceptionHandler.java.
 */
package com.example.orderadmin.controller;

import com.example.orderadmin.dto.ProductRequest;
import com.example.orderadmin.dto.ProductResponse;
import com.example.orderadmin.service.ProductService;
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

// @RestController handles REST requests and writes JSON directly to the HTTP response.
// @RequestMapping sets the base path "/api/products" for all endpoints in this controller.
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    /**
     * Injects ProductService through the constructor.
     *
     * @param productService service handling product rules and DTO conversions
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Lists products, optionally filtered by name/SKU search text and/or category ID.
     * Request comes from: Angular product-list page -> ProductService.getProducts() (or Postman)
     * API: GET /api/products?search=&categoryId=
     * Calls next: ProductService.getAllProducts()
     * Returns: 200 OK with a list of ProductResponse DTOs; 400 if categoryId is not a number.
     *
     * @param search optional partial product name or SKU
     * @param categoryId optional category ID filter
     * @return HTTP 200 response with matching products
     */
    // @GetMapping maps HTTP GET "/api/products" requests to this method.
    // @RequestParam(required = false) reads optional query parameters from the URL.
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId) {
        List<ProductResponse> products = productService.getAllProducts(search, categoryId);
        return ResponseEntity.ok(products);
    }

    /**
     * Fetches one product by its ID.
     * Request comes from: Angular product-detail or product-form page -> ProductService.getProductById() (or Postman)
     * API: GET /api/products/{id}
     * Calls next: ProductService.getProductById()
     * Returns: 200 OK with the ProductResponse on success; 404 Not Found if missing.
     *
     * @param id product primary key from the URL path
     * @return HTTP 200 response containing the product
     */
    // @PathVariable binds "{id}" from the URL to the method parameter.
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * Creates a new product after validating fields and active category rules.
     * Request comes from: Angular product-form page -> ProductService.createProduct() (or Postman)
     * API: POST /api/products
     * Calls next: ProductService.createProduct()
     * Returns: 201 Created with the saved ProductResponse;
     *          400 on invalid input, 404 if categoryId is missing, or 409 on duplicate SKU or inactive category.
     *
     * @param request validated product payload
     * @return HTTP 201 response containing the created product
     */
    // @PostMapping maps HTTP POST "/api/products" requests; @Valid validates @RequestBody fields first.
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse created = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Updates an existing product or changes its active status.
     * Request comes from: Angular product-form or product-list page -> ProductService.updateProduct() (or Postman)
     * API: PUT /api/products/{id}
     * Calls next: ProductService.updateProduct()
     * Returns: 200 OK with the updated ProductResponse;
     *          400 on invalid input, 404 if product/category is missing, or 409 on duplicate SKU or moving to an inactive category.
     *
     * @param id product primary key from the URL path
     * @param request validated updated product payload
     * @return HTTP 200 response containing the updated product
     */
    // @PutMapping maps HTTP PUT "/api/products/{id}" requests to this method.
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        ProductResponse updated = productService.updateProduct(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * Deletes a product when it has not been used in any order.
     * Request comes from: Angular product-list or product-detail page -> ProductService.deleteProduct() (or Postman)
     * API: DELETE /api/products/{id}
     * Calls next: ProductService.deleteProduct()
     * Returns: 204 No Content on success; 404 if missing, or 409 if the product is used in an order.
     *
     * @param id product primary key from the URL path
     * @return HTTP 204 empty response
     */
    // @DeleteMapping maps HTTP DELETE "/api/products/{id}" requests to this method.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
