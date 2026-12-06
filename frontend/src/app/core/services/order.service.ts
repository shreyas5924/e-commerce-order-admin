/*
 * Purpose: Sends HTTP requests for sales orders between Angular pages and Spring Boot SalesOrderController.
 * Works with: core/api-url.ts, core/models/order.model.ts, pages/orders/*, and backend SalesOrderController.java.
 */
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-url';
import {
  Order,
  OrderCreateRequest,
  OrderStatusRequest,
  OrderUpdateRequest
} from '../models/order.model';

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private readonly url = `${API_URL}/orders`;

  constructor(private http: HttpClient) {}

  /**
   * Lists orders filtered optionally by search text, status, fromDate, and toDate.
   * Called by: OrderList.loadOrders() in pages/orders/order-list/order-list.ts
   * Calls: GET http://localhost:8080/api/orders?search=&status=&fromDate=&toDate= -> SalesOrderController.getAllOrders()
   */
  getOrders(
    search = '',
    status = '',
    fromDate = '',
    toDate = ''
  ): Observable<Order[]> {
    let params = new HttpParams();
    const trimmedSearch = search.trim();
    if (trimmedSearch.length > 0) {
      params = params.set('search', trimmedSearch);
    }
    if (status.trim().length > 0) {
      params = params.set('status', status.trim());
    }
    if (fromDate.trim().length > 0) {
      params = params.set('fromDate', fromDate.trim());
    }
    if (toDate.trim().length > 0) {
      params = params.set('toDate', toDate.trim());
    }
    return this.http.get<Order[]>(this.url, { params });
  }

  /**
   * Loads one order with its line items, totals, and status timestamps.
   * Called by: OrderDetail.loadOrder() in pages/orders/order-detail/order-detail.ts
   * Calls: GET http://localhost:8080/api/orders/{id} -> SalesOrderController.getOrderById()
   */
  getOrderById(id: number): Observable<Order> {
    return this.http.get<Order>(`${this.url}/${id}`);
  }

  /**
   * Sends a new order to the backend.
   * Called by: OrderCreate.saveOrder() in pages/orders/order-create/order-create.ts
   * Calls: POST http://localhost:8080/api/orders -> SalesOrderController.createOrder()
   */
  createOrder(request: OrderCreateRequest): Observable<Order> {
    return this.http.post<Order>(this.url, request);
  }

  /**
   * Changes the customer assigned to a DRAFT order.
   * Called by: OrderDetail.changeCustomer() in pages/orders/order-detail/order-detail.ts
   * Calls: PUT http://localhost:8080/api/orders/{id} -> SalesOrderController.updateOrderCustomer()
   */
  updateOrderCustomer(id: number, request: OrderUpdateRequest): Observable<Order> {
    return this.http.put<Order>(`${this.url}/${id}`, request);
  }

  /**
   * Changes the status of an order (DRAFT -> CONFIRMED/CANCELLED, CONFIRMED -> FULFILLED/CANCELLED).
   * Called by: OrderDetail.confirmStatusChange() in pages/orders/order-detail/order-detail.ts
   * Calls: PUT http://localhost:8080/api/orders/{id}/status -> SalesOrderController.updateOrderStatus()
   */
  updateOrderStatus(id: number, request: OrderStatusRequest): Observable<Order> {
    return this.http.put<Order>(`${this.url}/${id}/status`, request);
  }

  /**
   * Deletes a DRAFT order and its items.
   * Called by: OrderList.confirmDelete() and OrderDetail.confirmAction()
   * Calls: DELETE http://localhost:8080/api/orders/{id} -> SalesOrderController.deleteOrder()
   */
  deleteOrder(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
