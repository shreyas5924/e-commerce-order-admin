/*
 * Purpose: Business rules and database coordination for products (list, search, filter, view, create, update, deactivate, delete).
 * Works with: repository/ProductRepository.java, repository/CategoryRepository.java, controller/ProductController.java, and exception classes.
 */
package com.example.orderadmin.service;

import com.example.orderadmin.dto.ProductRequest;
import com.example.orderadmin.dto.ProductResponse;
import com.example.orderadmin.entity.Category;
import com.example.orderadmin.entity.Product;
import com.example.orderadmin.exception.BusinessRuleException;
import com.example.orderadmin.exception.ResourceNotFoundException;
import com.example.orderadmin.repository.CategoryRepository;
import com.example.orderadmin.repository.OrderItemRepository;
import com.example.orderadmin.repository.ProductRepository;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Service marks this class as a Spring service holding product business rules.
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderItemRepository orderItemRepository;

    /**
     * Injects ProductRepository, CategoryRepository, and OrderItemRepository via constructor injection.
     *
     * @param productRepository repository for the product table
     * @param categoryRepository repository for looking up product categories
     * @param orderItemRepository repository used to verify a product is not used in any order before deleting
     */
    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.orderItemRepository = orderItemRepository;
    }

    /**
     * Lists products, optionally filtered by name/SKU search text and/or category ID.
     *
     * @param search optional partial name or SKU
     * @param categoryId optional category ID filter
     * @return list of matching ProductResponse DTOs ordered by product name
     */
    // @Transactional(readOnly = true) keeps the JPA session open so each product's Category name can be read cleanly.
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts(String search, Long categoryId) {
        List<Product> products;
        if (search != null && !search.trim().isEmpty()) {
            products = productRepository.searchProducts(search.trim(), categoryId);
        } else if (categoryId != null) {
            products = productRepository.findByCategoryCategoryIdOrderByProductNameAsc(categoryId);
        } else {
            products = productRepository.findAllByOrderByProductNameAsc();
        }

        List<ProductResponse> responses = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            responses.add(toResponse(products.get(i)));
        }
        return responses;
    }

    /**
     * Finds one product by ID, or throws 404 if no row exists.
     *
     * @param productId primary key of the product
     * @return ProductResponse DTO
     */
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {
        Product product = findProductOrThrow(productId);
        return toResponse(product);
    }

    /**
     * Creates a new product after validating unique SKU, category existence, and active category rule.
     * If active is omitted, defaults to true.
     *
     * @param request validated product details from the API caller
     * @return saved ProductResponse DTO
     */
    // @Transactional ensures the product insert rolls back cleanly if any rule fails.
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        String trimmedSku = request.getSku().trim();
        String trimmedName = normalizeProductName(request.getProductName());

        if (productRepository.existsBySkuIgnoreCase(trimmedSku)) {
            throw new BusinessRuleException("Product SKU '" + trimmedSku + "' already exists");
        }

        Category category = findCategoryOrThrow(request.getCategoryId());
        // FR-PRD-4: New products may only be placed in an active category.
        if (!category.isActive()) {
            throw new BusinessRuleException("Cannot create product in inactive category '" + category.getCategoryName() + "'");
        }

        boolean isActive = request.getActive() != null ? request.getActive() : true;
        Product product = new Product(
                trimmedSku,
                trimmedName,
                category,
                request.getUnitPrice().setScale(2, RoundingMode.HALF_UP),
                request.getStockQuantity(),
                normalizeDescription(request.getDescription()),
                isActive
        );

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    /**
     * Updates an existing product's fields or active flag.
     * Rejects moving a product to a different category that is inactive (409),
     * while allowing other edits when keeping a category that was later deactivated.
     *
     * @param productId ID of the product to update
     * @param request validated updated product details
     * @return updated ProductResponse DTO
     */
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductRequest request) {
        Product existing = findProductOrThrow(productId);
        String trimmedSku = request.getSku().trim();
        String trimmedName = normalizeProductName(request.getProductName());

        if (productRepository.existsBySkuIgnoreCaseAndProductIdNot(trimmedSku, productId)) {
            throw new BusinessRuleException("Product SKU '" + trimmedSku + "' already exists");
        }

        Category targetCategory = findCategoryOrThrow(request.getCategoryId());
        boolean categoryChanged = !existing.getCategory().getCategoryId().equals(targetCategory.getCategoryId());
        // FR-PRD-4: Moving to a different inactive category is rejected, but keeping the same category is allowed.
        if (categoryChanged && !targetCategory.isActive()) {
            throw new BusinessRuleException("Cannot move product to inactive category '" + targetCategory.getCategoryName() + "'");
        }

        existing.setSku(trimmedSku);
        existing.setProductName(trimmedName);
        existing.setCategory(targetCategory);
        existing.setUnitPrice(request.getUnitPrice().setScale(2, RoundingMode.HALF_UP));
        existing.setStockQuantity(request.getStockQuantity());
        existing.setDescription(normalizeDescription(request.getDescription()));
        if (request.getActive() != null) {
            existing.setActive(request.getActive());
        }

        Product saved = productRepository.save(existing);
        return toResponse(saved);
    }

    /**
     * Deletes a product by ID only if it does not appear in any sales order (FR-PRD-3).
     *
     * @param productId ID of the product to delete
     */
    @Transactional
    public void deleteProduct(Long productId) {
        Product existing = findProductOrThrow(productId);
        if (orderItemRepository.existsByProductProductId(productId)) {
            throw new BusinessRuleException("Product cannot be deleted because it is used in an order. Deactivate it instead");
        }
        productRepository.delete(existing);
        productRepository.flush();
    }

    /**
     * Looks up a Product by ID or throws ResourceNotFoundException (404).
     */
    private Product findProductOrThrow(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
    }

    /**
     * Looks up a Category by ID or throws ResourceNotFoundException (404).
     */
    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    /**
     * Trims productName and checks the 2-150 character rule after trimming whitespace.
     */
    private String normalizeProductName(String rawName) {
        String trimmed = rawName != null ? rawName.trim() : "";
        if (trimmed.length() < 2 || trimmed.length() > 150) {
            throw new IllegalArgumentException("Product name must be between 2 and 150 characters");
        }
        return trimmed;
    }

    /**
     * Trims optional description text or returns null when blank.
     */
    private String normalizeDescription(String rawDescription) {
        if (rawDescription == null) {
            return null;
        }
        String trimmed = rawDescription.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * Converts a Product entity into a ProductResponse DTO.
     */
    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getProductId(),
                product.getSku(),
                product.getProductName(),
                product.getCategory().getCategoryId(),
                product.getCategory().getCategoryName(),
                product.getUnitPrice(),
                product.getStockQuantity(),
                product.getDescription(),
                product.isActive()
        );
    }
}
