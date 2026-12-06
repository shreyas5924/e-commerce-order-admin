/*
 * Purpose: Business rules and database coordination for sales orders (create, filter/list, view, change customer, delete).
 * Works with: repository/SalesOrderRepository.java, repository/CustomerRepository.java, repository/ProductRepository.java,
 *             service/OrderCalculationService.java, controller/SalesOrderController.java, and exception classes.
 */
package com.example.orderadmin.service;

import com.example.orderadmin.dto.OrderCreateRequest;
import com.example.orderadmin.dto.OrderItemResponse;
import com.example.orderadmin.dto.OrderLineRequest;
import com.example.orderadmin.dto.OrderResponse;
import com.example.orderadmin.dto.OrderStatusRequest;
import com.example.orderadmin.dto.OrderUpdateRequest;
import com.example.orderadmin.entity.Customer;
import com.example.orderadmin.entity.OrderItem;
import com.example.orderadmin.entity.OrderStatus;
import com.example.orderadmin.entity.Product;
import com.example.orderadmin.entity.SalesOrder;
import com.example.orderadmin.exception.BusinessRuleException;
import com.example.orderadmin.exception.ResourceNotFoundException;
import com.example.orderadmin.repository.CustomerRepository;
import com.example.orderadmin.repository.ProductRepository;
import com.example.orderadmin.repository.SalesOrderRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Service marks this class as a Spring service bean managing sales order workflows.
@Service
public class SalesOrderService {

    private static final DateTimeFormatter ORDER_NUMBER_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final SalesOrderRepository salesOrderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderCalculationService orderCalculationService;

    /**
     * Injects repositories and OrderCalculationService via constructor injection.
     */
    public SalesOrderService(
            SalesOrderRepository salesOrderRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            OrderCalculationService orderCalculationService) {
        this.salesOrderRepository = salesOrderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderCalculationService = orderCalculationService;
    }

    /**
     * Lists and filters orders by search text, status, and optional date range.
     * Rejects future dates or From-after-To ranges with IllegalArgumentException (400 Bad Request).
     *
     * @param search optional order number or customer name
     * @param status optional order status
     * @param fromDate optional start date (inclusive)
     * @param toDate optional end date (inclusive of the entire day)
     * @return list of matching OrderResponse DTOs
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders(
            String search,
            OrderStatus status,
            LocalDate fromDate,
            LocalDate toDate) {
        LocalDate today = LocalDate.now();
        if (fromDate != null && fromDate.isAfter(today)) {
            throw new IllegalArgumentException("From date cannot be in the future");
        }
        if (toDate != null && toDate.isAfter(today)) {
            throw new IllegalArgumentException("To date cannot be in the future");
        }
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("From date cannot be after To date");
        }

        String normalizedSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        LocalDateTime fromStart = fromDate != null ? fromDate.atStartOfDay() : null;
        // FR-ORD-2: Include all timestamps on toDate by stopping strictly before (toDate + 1 day) at 00:00:00.
        LocalDateTime toExclusive = toDate != null ? toDate.plusDays(1).atStartOfDay() : null;

        List<SalesOrder> orders = salesOrderRepository.findFilteredOrders(
                normalizedSearch, status, fromStart, toExclusive);

        List<OrderResponse> responses = new ArrayList<>();
        for (int i = 0; i < orders.size(); i++) {
            responses.add(toResponse(orders.get(i)));
        }
        return responses;
    }

    /**
     * Fetches one sales order with all its line items, or throws 404 if missing.
     *
     * @param orderId primary key of the sales order
     * @return OrderResponse DTO
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        SalesOrder order = findOrderOrThrow(orderId);
        return toResponse(order);
    }

    /**
     * Creates a new DRAFT sales order for a customer with one or more active, non-duplicate products.
     * Runs inside a single transaction so any rejected line item rolls back the whole order.
     *
     * @param request validated order creation payload
     * @return saved OrderResponse DTO with backend-calculated totals
     */
    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        Customer customer = findCustomerOrThrow(request.getCustomerId());

        SalesOrder order = new SalesOrder();
        order.setOrderNumber(generateUniqueOrderNumber());
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.DRAFT);

        Set<Long> seenProductIds = new HashSet<>();
        List<OrderLineRequest> requestedLines = request.getItems();

        for (int i = 0; i < requestedLines.size(); i++) {
            OrderLineRequest line = requestedLines.get(i);
            Long productId = line.getProductId();

            // FR-ITM-4: Prevent the same product from appearing twice in one order.
            if (!seenProductIds.add(productId)) {
                throw new BusinessRuleException("Product ID " + productId + " cannot appear more than once in the same order");
            }

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

            // FR-ITM-5: Inactive products cannot be added to an order.
            if (!product.isActive()) {
                throw new BusinessRuleException("Inactive product '" + product.getProductName() + "' cannot be added to an order");
            }

            BigDecimal lineTotal = orderCalculationService.calculateLineTotal(
                    product.getUnitPrice(), line.getQuantity());
            OrderItem item = new OrderItem(product, line.getQuantity(), product.getUnitPrice(), lineTotal);
            order.addItem(item);
        }

        orderCalculationService.recalculateOrderTotals(order);
        SalesOrder saved = salesOrderRepository.save(order);
        return toResponse(saved);
    }

    /**
     * Changes the customer assigned to an existing order while it is still DRAFT (FR-ORD-4).
     *
     * @param orderId primary key of the order
     * @param request validated request containing the new customerId
     * @return updated OrderResponse DTO
     */
    @Transactional
    public OrderResponse updateOrderCustomer(Long orderId, OrderUpdateRequest request) {
        SalesOrder order = findOrderOrThrow(orderId);
        if (order.getOrderStatus() != OrderStatus.DRAFT) {
            throw new BusinessRuleException("Customer can only be changed when order status is DRAFT");
        }

        Customer newCustomer = findCustomerOrThrow(request.getCustomerId());
        order.setCustomer(newCustomer);

        SalesOrder saved = salesOrderRepository.save(order);
        return toResponse(saved);
    }

    /**
     * Deletes a DRAFT order and its items (FR-ORD-5). Rejects non-DRAFT orders with 409 Conflict.
     *
     * @param orderId primary key of the order to delete
     */
    @Transactional
    public void deleteOrder(Long orderId) {
        SalesOrder order = findOrderOrThrow(orderId);
        if (order.getOrderStatus() != OrderStatus.DRAFT) {
            throw new BusinessRuleException("Only DRAFT orders can be deleted");
        }
        salesOrderRepository.delete(order);
    }

    /**
     * Moves an order along the allowed status transitions (FR-ORD-6) and updates product stock
     * atomically inside one transaction.
     *
     * @param orderId primary key of the order
     * @param request validated target status
     * @return updated OrderResponse DTO with new status and timestamps
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatusRequest request) {
        SalesOrder order = findOrderOrThrow(orderId);
        OrderStatus currentStatus = order.getOrderStatus();
        OrderStatus targetStatus = request.getStatus();

        if (currentStatus == OrderStatus.DRAFT && targetStatus == OrderStatus.CONFIRMED) {
            confirmOrder(order);
        } else if (currentStatus == OrderStatus.CONFIRMED && targetStatus == OrderStatus.FULFILLED) {
            order.setOrderStatus(OrderStatus.FULFILLED);
            order.setFulfilledAt(LocalDateTime.now());
        } else if (currentStatus == OrderStatus.DRAFT && targetStatus == OrderStatus.CANCELLED) {
            order.setOrderStatus(OrderStatus.CANCELLED);
            order.setCancelledAt(LocalDateTime.now());
        } else if (currentStatus == OrderStatus.CONFIRMED && targetStatus == OrderStatus.CANCELLED) {
            cancelConfirmedOrder(order);
        } else {
            throw new BusinessRuleException(
                    "Cannot change order status from " + currentStatus + " to " + targetStatus);
        }

        SalesOrder saved = salesOrderRepository.save(order);
        return toResponse(saved);
    }

    /**
     * Verifies non-empty items and sufficient stock for every item before reducing stock (DRAFT -> CONFIRMED).
     */
    private void confirmOrder(SalesOrder order) {
        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) {
            throw new BusinessRuleException("Cannot confirm an empty order with no items");
        }

        // Check stock for all items first so insufficient stock on any item leaves everything unchanged.
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            Product product = item.getProduct();
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new BusinessRuleException(
                        "Insufficient stock for product '" + product.getProductName()
                                + "' (available: " + product.getStockQuantity()
                                + ", requested: " + item.getQuantity() + ")");
            }
        }

        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
        }

        order.setOrderStatus(OrderStatus.CONFIRMED);
        order.setConfirmedAt(LocalDateTime.now());
    }

    /**
     * Restores product stock when a CONFIRMED order is cancelled (CONFIRMED -> CANCELLED).
     */
    private void cancelConfirmedOrder(SalesOrder order) {
        List<OrderItem> items = order.getItems();
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
    }

    /**
     * Generates a unique order number in the format ORD-yyyyMMddHHmmssSSS.
     */
    private String generateUniqueOrderNumber() {
        LocalDateTime timestamp = LocalDateTime.now();
        String candidate = "ORD-" + ORDER_NUMBER_FORMAT.format(timestamp);
        while (salesOrderRepository.existsByOrderNumber(candidate)) {
            timestamp = timestamp.plusNanos(1_000_000L);
            candidate = "ORD-" + ORDER_NUMBER_FORMAT.format(timestamp);
        }
        return candidate;
    }

    /**
     * Looks up a SalesOrder by ID or throws ResourceNotFoundException (404).
     */
    public SalesOrder findOrderOrThrow(Long orderId) {
        return salesOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
    }

    /**
     * Looks up a Customer by ID or throws ResourceNotFoundException (404).
     */
    private Customer findCustomerOrThrow(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
    }

    /**
     * Converts a SalesOrder entity and its OrderItem children into an OrderResponse DTO.
     */
    public OrderResponse toResponse(SalesOrder order) {
        List<OrderItemResponse> itemResponses = new ArrayList<>();
        List<OrderItem> items = order.getItems();
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            itemResponses.add(new OrderItemResponse(
                    item.getOrderItemId(),
                    order.getOrderId(),
                    item.getProduct().getProductId(),
                    item.getProduct().getSku(),
                    item.getProduct().getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getLineTotal()
            ));
        }

        return new OrderResponse(
                order.getOrderId(),
                order.getOrderNumber(),
                order.getCustomer().getCustomerId(),
                order.getCustomer().getCustomerCode(),
                order.getCustomer().getFullName(),
                order.getOrderDate(),
                order.getOrderStatus(),
                order.getSubtotal(),
                order.getTaxAmount(),
                order.getGrandTotal(),
                order.getConfirmedAt(),
                order.getFulfilledAt(),
                order.getCancelledAt(),
                itemResponses
        );
    }
}
