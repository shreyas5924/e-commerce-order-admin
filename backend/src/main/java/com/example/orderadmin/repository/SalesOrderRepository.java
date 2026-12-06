/*
 * Purpose: Spring Data JPA repository for reading and writing rows in the 'sales_order' table.
 * Works with: entity/SalesOrder.java, service/SalesOrderService.java, and service/CustomerService.java.
 */
package com.example.orderadmin.repository;

import com.example.orderadmin.entity.OrderStatus;
import com.example.orderadmin.entity.SalesOrder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

    /**
     * Filters orders by optional search text (order number or customer name), optional status,
     * and optional date window [fromStart, toExclusive).
     * Uses @Query because combining optional filters across order and customer fields would
     * produce an unreadable Spring Data method name.
     * Used by: SalesOrderService.getAllOrders() -> reads 'sales_order' joined with 'customer'.
     *
     * @param search optional partial order number or customer full name (null when unused)
     * @param status optional OrderStatus filter (null when unused)
     * @param fromStart optional inclusive start timestamp (start of fromDate, or null)
     * @param toExclusive optional exclusive end timestamp (start of toDate + 1 day, or null)
     * @return matching orders sorted newest first
     */
    // @Query executes a JPQL filter query where any null parameter disables that filter clause.
    @Query("SELECT o FROM SalesOrder o JOIN o.customer c "
            + "WHERE (:search IS NULL OR LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:status IS NULL OR o.orderStatus = :status) "
            + "AND (:fromStart IS NULL OR o.orderDate >= :fromStart) "
            + "AND (:toExclusive IS NULL OR o.orderDate < :toExclusive) "
            + "ORDER BY o.orderDate DESC, o.orderId DESC")
    List<SalesOrder> findFilteredOrders(
            @Param("search") String search,
            @Param("status") OrderStatus status,
            @Param("fromStart") LocalDateTime fromStart,
            @Param("toExclusive") LocalDateTime toExclusive);

    /**
     * Checks whether a generated order number already exists in the table.
     * Used by: SalesOrderService.createOrder() -> reads 'sales_order'.
     */
    boolean existsByOrderNumber(String orderNumber);

    /**
     * Checks whether a customer has placed any order.
     * Used by: CustomerService.deleteCustomer() -> reads 'sales_order'.
     */
    boolean existsByCustomerCustomerId(Long customerId);

    /**
     * Counts orders matching a single status for the dashboard summary (FR-DSH-2).
     * Used by: DashboardService.getSummary() -> reads 'sales_order'.
     */
    long countByOrderStatus(OrderStatus orderStatus);

    /**
     * Sums grandTotal across the given order statuses (CONFIRMED and FULFILLED for FR-DSH-3).
     * Uses @Query with COALESCE so an empty result returns 0 instead of null.
     * Used by: DashboardService.getSummary() -> reads 'sales_order'.
     */
    @Query("SELECT COALESCE(SUM(o.grandTotal), 0) FROM SalesOrder o WHERE o.orderStatus IN :statuses")
    BigDecimal sumGrandTotalByOrderStatusIn(@Param("statuses") List<OrderStatus> statuses);

    /**
     * Counts delayed orders whose status is in the given list and orderDate is before the cutoff (FR-DSH-4).
     * Used by: DashboardService.getSummary() -> reads 'sales_order'.
     */
    long countByOrderStatusInAndOrderDateBefore(List<OrderStatus> statuses, LocalDateTime cutoff);

    /**
     * Fetches the 5 most recent orders for the dashboard summary (FR-DSH-5).
     * Used by: DashboardService.getSummary() -> reads 'sales_order'.
     */
    List<SalesOrder> findTop5ByOrderByOrderDateDescOrderIdDesc();
}
