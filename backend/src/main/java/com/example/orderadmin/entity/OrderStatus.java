/*
 * Purpose: Enum defining the four allowed lifecycle statuses of a sales order.
 * Works with: entity/SalesOrder.java, service/SalesOrderService.java, and dto/OrderResponse.java.
 */
package com.example.orderadmin.entity;

public enum OrderStatus {
    DRAFT,
    CONFIRMED,
    FULFILLED,
    CANCELLED
}
