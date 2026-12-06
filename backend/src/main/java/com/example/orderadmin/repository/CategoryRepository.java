/*
 * Purpose: Spring Data JPA repository for reading and writing rows in the 'category' table.
 * Works with: entity/Category.java and service/CategoryService.java (plus ProductService in Task 5).
 */
package com.example.orderadmin.repository;

import com.example.orderadmin.entity.Category;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// Extending JpaRepository gives standard save, findById, findAll, and deleteById methods automatically.
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Lists all categories sorted alphabetically by name.
     * Used by: CategoryService.getAllCategories() -> reads the 'category' table.
     *
     * @return all category rows ordered by categoryName ascending
     */
    List<Category> findAllByOrderByCategoryNameAsc();

    /**
     * Searches categories whose name contains the search text (case-insensitive), sorted by name.
     * Used by: CategoryService.getAllCategories() -> reads the 'category' table.
     *
     * @param search partial name text typed by staff
     * @return matching category rows ordered by categoryName ascending
     */
    List<Category> findByCategoryNameContainingIgnoreCaseOrderByCategoryNameAsc(String search);

    /**
     * Checks whether a category with the same name already exists (ignoring upper/lower case) before creating one.
     * Used by: CategoryService.createCategory() -> reads the 'category' table.
     *
     * @param categoryName candidate category name
     * @return true if a matching category exists
     */
    boolean existsByCategoryNameIgnoreCase(String categoryName);

    /**
     * Checks whether a different category already uses this name before updating an existing category.
     * Used by: CategoryService.updateCategory() -> reads the 'category' table.
     *
     * @param categoryName candidate category name
     * @param categoryId ID of the category being edited (excluded from the check)
     * @return true if another row already has this name
     */
    boolean existsByCategoryNameIgnoreCaseAndCategoryIdNot(String categoryName, Long categoryId);
}
