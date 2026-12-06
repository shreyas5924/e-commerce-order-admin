/*
 * Purpose: Business rules and database coordination for order items (list, view, add, update quantity, remove)
 *          and recalculating parent order totals on every change.
 * Works with: repository/OrderItemRepository.java, repository/SalesOrderRepository.java, repository/ProductRepository.java,
 *             service/OrderCalculationService.java, controller/OrderItemController.java, and exception classes.
 */
package com.example.orderadmin.service;

import com.example.orderadmin.dto.OrderItemCreateRequest;
import com.example.orderadmin.dto.OrderItemResponse;
import com.example.orderadmin.dto.OrderItemUpdateRequest;
import com.example.orderadmin.entity.OrderItem;
import com.example.orderadmin.entity.OrderStatus;
import com.example.orderadmin.entity.Product;
import com.example.orderadmin.entity.SalesOrder;
import com.example.orderadmin.exception.BusinessRuleException;
import com.example.orderadmin.exception.ResourceNotFoundException;
import com.example.orderadmin.repository.OrderItemRepository;
import com.example.orderadmin.repository.ProductRepository;
import com.example.orderadmin.repository.SalesOrderRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Service marks this class as a Spring service holding order item rules.
@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final ProductRepository productRepository;
    private final OrderCalculationService orderCalculationService;

    /**
     * Injects repositories and OrderCalculationService via constructor injection.
     */
    public OrderItemService(
            OrderItemRepository orderItemRepository,
            SalesOrderRepository salesOrderRepository,
            ProductRepository productRepository,
            OrderCalculationService orderCalculationService) {
        this.orderItemRepository = orderItemRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.productRepository = productRepository;
        this.orderCalculationService = orderCalculationService;
    }

    /**
     * Lists order items for a given order, or all order items if orderId is omitted.
     *
     * @param orderId optional parent sales order ID
     * @return list of OrderItemResponse DTOs
     */
    @Transactional(readOnly = true)
    public List<OrderItemResponse> getOrderItems(Long orderId) {
        List<OrderItem> items;
        if (orderId != null) {
            items = orderItemRepository.findBySalesOrderOrderIdOrderByOrderItemIdAsc(orderId);
        } else {
            items = orderItemRepository.findAllByOrderByOrderItemIdAsc();
        }

        List<OrderItemResponse> responses = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            responses.add(toResponse(items.get(i)));
        }
        return responses;
    }

    /**
     * Fetches one order item by ID, or throws 404 if missing.
     *
     * @param orderItemId primary key of the order item
     * @return OrderItemResponse DTO
     */
    @Transactional(readOnly = true)
    public OrderItemResponse getOrderItemById(Long orderItemId) {
        OrderItem item = findOrderItemOrThrow(orderItemId);
        return toResponse(item);
    }

    /**
     * Adds a new product line to an existing DRAFT order and recalculates the order totals.
     *
     * @param request validated orderId, productId, and quantity
     * @return saved OrderItemResponse DTO
     */
    @Transactional
    public OrderItemResponse addOrderItem(OrderItemCreateRequest request) {
        SalesOrder order = salesOrderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + request.getOrderId()));

        // FR-ITM-2: Items can only be added while the order is DRAFT.
        if (order.getOrderStatus() != OrderStatus.DRAFT) {
            throw new BusinessRuleException("Items can only be added when order status is DRAFT");
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        // FR-ITM-5: Inactive products cannot be added to an order.
        if (!product.isActive()) {
            throw new BusinessRuleException("Inactive product '" + product.getProductName() + "' cannot be added to an order");
        }

        // FR-ITM-4: Same product cannot appear twice in one order.
        if (orderItemRepository.existsBySalesOrderOrderIdAndProductProductId(
                order.getOrderId(), product.getProductId())) {
            throw new BusinessRuleException("Product '" + product.getProductName() + "' is already in this order");
        }

        BigDecimal lineTotal = orderCalculationService.calculateLineTotal(
                product.getUnitPrice(), request.getQuantity());
        OrderItem item = new OrderItem(product, request.getQuantity(), product.getUnitPrice(), lineTotal);
        order.addItem(item);

        orderCalculationService.recalculateOrderTotals(order);
        OrderItem savedItem = orderItemRepository.saveAndFlush(item);
        salesOrderRepository.save(order);
        return toResponse(savedItem);
    }

    /**
     * Updates the quantity of an existing item in a DRAFT order and recalculates order totals (FR-ITM-3).
     *
     * @param orderItemId primary key of the order item to update
     * @param request validated new quantity
     * @return updated OrderItemResponse DTO
     */
    @Transactional
    public OrderItemResponse updateOrderItem(Long orderItemId, OrderItemUpdateRequest request) {
        OrderItem item = findOrderItemOrThrow(orderItemId);
        SalesOrder order = item.getSalesOrder();

        // FR-ITM-2 / TS-10: Reject editing items of non-DRAFT orders with 409 Conflict.
        if (order.getOrderStatus() != OrderStatus.DRAFT) {
            throw new BusinessRuleException("Items can only be edited when order status is DRAFT");
        }

        item.setQuantity(request.getQuantity());
        orderCalculationService.recalculateOrderTotals(order);

        salesOrderRepository.save(order);
        return toResponse(item);
    }

    /**
     * Removes an item from a DRAFT order and recalculates order totals.
     * Removing the last remaining item leaves the DRAFT order with totals of 0.00 (FR-ITM-2).
     *
     * @param orderItemId primary key of the order item to delete
     */
    @Transactional
    public void deleteOrderItem(Long orderItemId) {
        OrderItem item = findOrderItemOrThrow(orderItemId);
        SalesOrder order = item.getSalesOrder();

        if (order.getOrderStatus() != OrderStatus.DRAFT) {
            throw new BusinessRuleException("Items can only be removed when order status is DRAFT");
        }

        order.removeItem(item);
        orderCalculationService.recalculateOrderTotals(order);
        salesOrderRepository.save(order);
    }

    /**
     * Looks up an OrderItem by ID or throws ResourceNotFoundException (404).
     */
    private OrderItem findOrderItemOrThrow(Long orderItemId) {
        return orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + orderItemId));
    }

    /**
     * Converts an OrderItem entity into an OrderItemResponse DTO.
     */
    private OrderItemResponse toResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getOrderItemId(),
                item.getSalesOrder().getOrderId(),
                item.getProduct().getProductId(),
                item.getProduct().getSku(),
                item.getProduct().getProductName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
        );
    }
}
