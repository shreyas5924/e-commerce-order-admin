/*
 * Purpose: REST controller exposing endpoints to list, filter, view, create, update customer on, and delete DRAFT sales orders.
 * Works with: service/SalesOrderService.java, dto/OrderCreateRequest.java, dto/OrderUpdateRequest.java,
 *             dto/OrderResponse.java, and exception/GlobalExceptionHandler.java.
 */
package com.example.orderadmin.controller;

import com.example.orderadmin.dto.OrderCreateRequest;
import com.example.orderadmin.dto.OrderResponse;
import com.example.orderadmin.dto.OrderStatusRequest;
import com.example.orderadmin.dto.OrderUpdateRequest;
import com.example.orderadmin.entity.OrderStatus;
import com.example.orderadmin.service.SalesOrderService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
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

// @RestController marks this class as a JSON REST controller.
// @RequestMapping sets "/api/orders" as the base path for all order endpoints.
@RestController
@RequestMapping("/api/orders")
public class SalesOrderController {

    private final SalesOrderService salesOrderService;

    /**
     * Injects SalesOrderService through the constructor.
     *
     * @param salesOrderService service handling order creation, filtering, and business rules
     */
    public SalesOrderController(SalesOrderService salesOrderService) {
        this.salesOrderService = salesOrderService;
    }

    /**
     * Lists orders filtered optionally by search text, status, and from/to dates.
     * Request comes from: Angular order-list page -> OrderService.getOrders() (or Postman)
     * API: GET /api/orders?search=&status=&fromDate=&toDate=
     * Calls next: SalesOrderService.getAllOrders()
     * Returns: 200 OK with matching OrderResponse list;
     *          400 Bad Request if a date format is invalid, in the future, or fromDate is after toDate.
     *
     * @param search optional order number or customer name
     * @param status optional order status
     * @param fromDate optional start date (yyyy-MM-dd)
     * @param toDate optional end date (yyyy-MM-dd)
     * @return HTTP 200 response containing matching orders
     */
    // @DateTimeFormat ensures query string dates match the yyyy-MM-dd ISO date format.
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        List<OrderResponse> orders = salesOrderService.getAllOrders(search, status, fromDate, toDate);
        return ResponseEntity.ok(orders);
    }

    /**
     * Fetches one order with its line items, totals, and status timestamps.
     * Request comes from: Angular order-detail page -> OrderService.getOrderById() (or Postman)
     * API: GET /api/orders/{id}
     * Calls next: SalesOrderService.getOrderById()
     * Returns: 200 OK with OrderResponse on success; 404 Not Found if no order exists with that ID.
     *
     * @param id order primary key from URL path
     * @return HTTP 200 response containing the order details
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        OrderResponse order = salesOrderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    /**
     * Creates a new DRAFT order with one or more items and backend-calculated totals.
     * Request comes from: Angular order-create page -> OrderService.createOrder() (or Postman)
     * API: POST /api/orders
     * Calls next: SalesOrderService.createOrder()
     * Returns: 201 Created with the saved OrderResponse;
     *          400 on empty items or invalid quantity, 404 if customer/product is missing,
     *          or 409 if a product is repeated or inactive.
     *
     * @param request validated order creation payload
     * @return HTTP 201 response containing the newly created order
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        OrderResponse created = salesOrderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Changes the customer assigned to a DRAFT order.
     * Request comes from: Angular order-detail page -> OrderService.updateOrderCustomer() (or Postman)
     * API: PUT /api/orders/{id}
     * Calls next: SalesOrderService.updateOrderCustomer()
     * Returns: 200 OK with updated OrderResponse;
     *          400 on invalid input, 404 if order/customer is missing, or 409 if order is not DRAFT.
     *
     * @param id order primary key from URL path
     * @param request validated request containing replacement customerId
     * @return HTTP 200 response containing the updated order
     */
    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> updateOrderCustomer(
            @PathVariable Long id,
            @Valid @RequestBody OrderUpdateRequest request) {
        OrderResponse updated = salesOrderService.updateOrderCustomer(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * Moves an order to a new allowed status and updates product stock when confirming or cancelling.
     * Request comes from: Angular order-detail page -> OrderService.updateOrderStatus() (or Postman)
     * API: PUT /api/orders/{id}/status
     * Calls next: SalesOrderService.updateOrderStatus()
     * Returns: 200 OK with updated OrderResponse;
     *          400 if status is missing/invalid, 404 if order missing,
     *          or 409 if transition is illegal, order is empty, or stock is insufficient.
     *
     * @param id order primary key from URL path
     * @param request validated target status payload
     * @return HTTP 200 response containing the updated order
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusRequest request) {
        OrderResponse updated = salesOrderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * Deletes a DRAFT order along with its order items.
     * Request comes from: Angular order-detail or order-list page -> OrderService.deleteOrder() (or Postman)
     * API: DELETE /api/orders/{id}
     * Calls next: SalesOrderService.deleteOrder()
     * Returns: 204 No Content on success; 404 if missing, or 409 if order is not DRAFT.
     *
     * @param id order primary key from URL path
     * @return HTTP 204 empty response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        salesOrderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
