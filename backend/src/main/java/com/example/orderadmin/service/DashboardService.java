/*
 * Purpose: Aggregates catalogue counts, order status counts, total sales, delayed orders, and recent orders.
 * Works with: repository/CategoryRepository.java, repository/ProductRepository.java, repository/CustomerRepository.java,
 *             repository/SalesOrderRepository.java, service/SalesOrderService.java, and controller/DashboardController.java.
 */
package com.example.orderadmin.service;

import com.example.orderadmin.dto.DashboardResponse;
import com.example.orderadmin.dto.OrderResponse;
import com.example.orderadmin.entity.OrderStatus;
import com.example.orderadmin.entity.SalesOrder;
import com.example.orderadmin.repository.CategoryRepository;
import com.example.orderadmin.repository.CustomerRepository;
import com.example.orderadmin.repository.ProductRepository;
import com.example.orderadmin.repository.SalesOrderRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Service marks this class as a Spring service holding dashboard aggregation logic.
@Service
public class DashboardService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderService salesOrderService;

    /**
     * Injects all repositories and SalesOrderService via constructor injection.
     */
    public DashboardService(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            SalesOrderRepository salesOrderRepository,
            SalesOrderService salesOrderService) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.salesOrderService = salesOrderService;
    }

    /**
     * Computes all dashboard summary numbers and fetches the 5 most recent orders.
     *
     * @return DashboardResponse DTO containing counts, total sales, delayed orders, and recent orders
     */
    @Transactional(readOnly = true)
    public DashboardResponse getSummary() {
        long totalCategories = categoryRepository.count();
        long activeProducts = productRepository.countByActiveTrue();
        long totalCustomers = customerRepository.count();

        long draftOrders = salesOrderRepository.countByOrderStatus(OrderStatus.DRAFT);
        long confirmedOrders = salesOrderRepository.countByOrderStatus(OrderStatus.CONFIRMED);
        long fulfilledOrders = salesOrderRepository.countByOrderStatus(OrderStatus.FULFILLED);
        long cancelledOrders = salesOrderRepository.countByOrderStatus(OrderStatus.CANCELLED);

        List<OrderStatus> salesStatuses = Arrays.asList(OrderStatus.CONFIRMED, OrderStatus.FULFILLED);
        BigDecimal totalSales = salesOrderRepository.sumGrandTotalByOrderStatusIn(salesStatuses)
                .setScale(2, RoundingMode.HALF_UP);

        // FR-DSH-4: Delayed orders are DRAFT or CONFIRMED orders placed more than 3 days ago.
        List<OrderStatus> openStatuses = Arrays.asList(OrderStatus.DRAFT, OrderStatus.CONFIRMED);
        LocalDateTime delayedCutoff = LocalDateTime.now().minusDays(3);
        long delayedOrders = salesOrderRepository.countByOrderStatusInAndOrderDateBefore(openStatuses, delayedCutoff);

        List<SalesOrder> topFive = salesOrderRepository.findTop5ByOrderByOrderDateDescOrderIdDesc();
        List<OrderResponse> recentOrders = new ArrayList<>();
        for (int i = 0; i < topFive.size(); i++) {
            recentOrders.add(salesOrderService.toResponse(topFive.get(i)));
        }

        return new DashboardResponse(
                totalCategories,
                activeProducts,
                totalCustomers,
                draftOrders,
                confirmedOrders,
                fulfilledOrders,
                cancelledOrders,
                totalSales,
                delayedOrders,
                recentOrders
        );
    }
}
