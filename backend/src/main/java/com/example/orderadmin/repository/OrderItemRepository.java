/*
 * Purpose: Spring Data JPA repository for reading and writing rows in the 'order_item' table.
 * Works with: entity/OrderItem.java, service/ProductService.java, service/SalesOrderService.java, and service/OrderItemService.java.
 */
package com.example.orderadmin.repository;

import com.example.orderadmin.entity.OrderItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Lists all order items ordered by item ID.
     * Used by: OrderItemService.getOrderItems() -> reads 'order_item'.
     */
    List<OrderItem> findAllByOrderByOrderItemIdAsc();

    /**
     * Lists all order items belonging to one sales order.
     * Used by: OrderItemService.getOrderItems() -> reads 'order_item'.
     */
    List<OrderItem> findBySalesOrderOrderIdOrderByOrderItemIdAsc(Long orderId);

    /**
     * Checks whether a product appears in any order item before allowing product deletion (FR-PRD-3).
     * Used by: ProductService.deleteProduct() -> reads 'order_item'.
     */
    boolean existsByProductProductId(Long productId);

    /**
     * Checks whether a product is already present in the given order (FR-ITM-4).
     * Used by: OrderItemService.addOrderItem() -> reads 'order_item'.
     */
    boolean existsBySalesOrderOrderIdAndProductProductId(Long orderId, Long productId);
}
