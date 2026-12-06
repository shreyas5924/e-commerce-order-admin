/*
 * Purpose: Spring Data JPA repository for reading and writing rows in the 'product' table.
 * Works with: entity/Product.java, service/ProductService.java, and service/CategoryService.java.
 */
package com.example.orderadmin.repository;

import com.example.orderadmin.entity.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Lists all products sorted alphabetically by product name.
     * Used by: ProductService.getAllProducts() -> reads the 'product' table.
     *
     * @return all products ordered by productName ascending
     */
    List<Product> findAllByOrderByProductNameAsc();

    /**
     * Lists all products belonging to a specific category, sorted by product name.
     * Used by: ProductService.getAllProducts() -> reads the 'product' table.
     *
     * @param categoryId ID of the category to filter by
     * @return matching products ordered by productName ascending
     */
    List<Product> findByCategoryCategoryIdOrderByProductNameAsc(Long categoryId);

    /**
     * Searches products by partial product name or SKU, optionally narrowed to one category.
     * Uses @Query because combining (name OR sku) AND optional categoryId in a Spring Data method name
     * would be hard to read and easy to mis-group.
     * Used by: ProductService.getAllProducts() -> reads the 'product' table.
     *
     * @param search lowercase or mixed-case search text matched against productName or sku
     * @param categoryId optional category ID (null means search across all categories)
     * @return matching products ordered by productName ascending
     */
    // @Query runs a JPQL query directly against the Product entity fields and its Category association.
    @Query("SELECT p FROM Product p "
            + "WHERE (:categoryId IS NULL OR p.category.categoryId = :categoryId) "
            + "AND (LOWER(p.productName) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "ORDER BY p.productName ASC")
    List<Product> searchProducts(@Param("search") String search, @Param("categoryId") Long categoryId);

    /**
     * Checks whether a SKU is already used by any product.
     * Used by: ProductService.createProduct() -> reads the 'product' table.
     *
     * @param sku candidate SKU code
     * @return true if a product already has that SKU
     */
    boolean existsBySkuIgnoreCase(String sku);

    /**
     * Checks whether a different product already uses this SKU when updating an existing product.
     * Used by: ProductService.updateProduct() -> reads the 'product' table.
     *
     * @param sku candidate SKU code
     * @param productId ID of the product currently being edited
     * @return true if another product has the same SKU
     */
    boolean existsBySkuIgnoreCaseAndProductIdNot(String sku, Long productId);

    /**
     * Checks whether at least one product belongs to the given category.
     * Used by: CategoryService.deleteCategory() -> reads the 'product' table.
     *
     * @param categoryId category primary key
     * @return true if any product references this category
     */
    boolean existsByCategoryCategoryId(Long categoryId);

    /**
     * Counts all currently active products for the dashboard summary (FR-DSH-1).
     * Used by: DashboardService.getSummary() -> reads the 'product' table.
     */
    long countByActiveTrue();
}
