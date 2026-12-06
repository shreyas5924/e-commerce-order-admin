/*
 * Purpose: REST controller exposing CRUD endpoints for order items under /api/order-items.
 * Works with: service/OrderItemService.java, dto/OrderItemCreateRequest.java, dto/OrderItemUpdateRequest.java,
 *             dto/OrderItemResponse.java, and exception/GlobalExceptionHandler.java.
 */
package com.example.orderadmin.controller;

import com.example.orderadmin.dto.OrderItemCreateRequest;
import com.example.orderadmin.dto.OrderItemResponse;
import com.example.orderadmin.dto.OrderItemUpdateRequest;
import com.example.orderadmin.service.OrderItemService;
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

// @RestController marks this class as a JSON REST controller.
// @RequestMapping sets "/api/order-items" as the base URL for all order item endpoints.
@RestController
@RequestMapping("/api/order-items")
public class OrderItemController {

    private final OrderItemService orderItemService;

    /**
     * Injects OrderItemService through the constructor.
     *
     * @param orderItemService service managing order line items and order total recalculations
     */
    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    /**
     * Lists order items for one order, or all order items if orderId is omitted.
     * Request comes from: Angular order-detail page or Postman
     * API: GET /api/order-items?orderId=
     * Calls next: OrderItemService.getOrderItems()
     * Returns: 200 OK with a list of OrderItemResponse objects.
     *
     * @param orderId optional parent order ID filter
     * @return HTTP 200 response containing order items
     */
    @GetMapping
    public ResponseEntity<List<OrderItemResponse>> getOrderItems(
            @RequestParam(required = false) Long orderId) {
        List<OrderItemResponse> items = orderItemService.getOrderItems(orderId);
        return ResponseEntity.ok(items);
    }

    /**
     * Fetches one order item by ID.
     * Request comes from: Postman or order item inspection
     * API: GET /api/order-items/{id}
     * Calls next: OrderItemService.getOrderItemById()
     * Returns: 200 OK with OrderItemResponse; 404 Not Found if missing.
     *
     * @param id order item primary key
     * @return HTTP 200 response containing the requested order item
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderItemResponse> getOrderItemById(@PathVariable Long id) {
        OrderItemResponse item = orderItemService.getOrderItemById(id);
        return ResponseEntity.ok(item);
    }

    /**
     * Adds a new product line item to a DRAFT order and recalculates order totals.
     * Request comes from: Angular order-detail page -> OrderItemService.addItem() (or Postman)
     * API: POST /api/order-items
     * Calls next: OrderItemService.addOrderItem()
     * Returns: 201 Created with OrderItemResponse;
     *          400 on invalid quantity, 404 if order/product missing,
     *          or 409 if order is not DRAFT, product is inactive, or product is already in the order.
     *
     * @param request validated order item creation payload
     * @return HTTP 201 response containing the created order item
     */
    @PostMapping
    public ResponseEntity<OrderItemResponse> addOrderItem(@Valid @RequestBody OrderItemCreateRequest request) {
        OrderItemResponse created = orderItemService.addOrderItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Changes the quantity of an order item in a DRAFT order and recalculates order totals.
     * Request comes from: Angular order-detail page -> OrderItemService.updateItemQuantity() (or Postman)
     * API: PUT /api/order-items/{id}
     * Calls next: OrderItemService.updateOrderItem()
     * Returns: 200 OK with updated OrderItemResponse;
     *          400 if quantity < 1, 404 if item missing, or 409 if order is not DRAFT.
     *
     * @param id order item primary key
     * @param request validated new quantity payload
     * @return HTTP 200 response containing the updated order item
     */
    @PutMapping("/{id}")
    public ResponseEntity<OrderItemResponse> updateOrderItem(
            @PathVariable Long id,
            @Valid @RequestBody OrderItemUpdateRequest request) {
        OrderItemResponse updated = orderItemService.updateOrderItem(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * Removes an order item from a DRAFT order and recalculates order totals.
     * Request comes from: Angular order-detail page -> OrderItemService.removeItem() (or Postman)
     * API: DELETE /api/order-items/{id}
     * Calls next: OrderItemService.deleteOrderItem()
     * Returns: 204 No Content on success; 404 if missing, or 409 if order is not DRAFT.
     *
     * @param id order item primary key
     * @return HTTP 204 empty response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrderItem(@PathVariable Long id) {
        orderItemService.deleteOrderItem(id);
        return ResponseEntity.noContent().build();
    }
}
