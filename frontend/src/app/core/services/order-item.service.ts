/*
 * Purpose: Sends HTTP requests for order items between OrderDetail and Spring Boot OrderItemController.
 * Works with: core/api-url.ts, core/models/order.model.ts, pages/orders/order-detail/order-detail.ts, and backend OrderItemController.java.
 */
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-url';
import {
  OrderItem,
  OrderItemCreateRequest,
  OrderItemUpdateRequest
} from '../models/order.model';

@Injectable({
  providedIn: 'root'
})
export class OrderItemService {
  private readonly url = `${API_URL}/order-items`;

  constructor(private http: HttpClient) {}

  /**
   * Lists order items for a specific order, or all order items if orderId is omitted.
   * Called by: OrderDetail or Postman checks
   * Calls: GET http://localhost:8080/api/order-items?orderId=... -> OrderItemController.getOrderItems()
   */
  getOrderItems(orderId?: number): Observable<OrderItem[]> {
    let params = new HttpParams();
    if (orderId !== undefined) {
      params = params.set('orderId', String(orderId));
    }
    return this.http.get<OrderItem[]>(this.url, { params });
  }

  /**
   * Adds a new product line item to a DRAFT order.
   * Called by: OrderDetail.addItem() in pages/orders/order-detail/order-detail.ts
   * Calls: POST http://localhost:8080/api/order-items -> OrderItemController.addOrderItem()
   */
  addItem(request: OrderItemCreateRequest): Observable<OrderItem> {
    return this.http.post<OrderItem>(this.url, request);
  }

  /**
   * Updates the quantity of an item in a DRAFT order.
   * Called by: OrderDetail.saveItemQuantity() in pages/orders/order-detail/order-detail.ts
   * Calls: PUT http://localhost:8080/api/order-items/{id} -> OrderItemController.updateOrderItem()
   */
  updateItemQuantity(id: number, request: OrderItemUpdateRequest): Observable<OrderItem> {
    return this.http.put<OrderItem>(`${this.url}/${id}`, request);
  }

  /**
   * Removes an item from a DRAFT order.
   * Called by: OrderDetail.confirmAction() in pages/orders/order-detail/order-detail.ts
   * Calls: DELETE http://localhost:8080/api/order-items/{id} -> OrderItemController.deleteOrderItem()
   */
  removeItem(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
