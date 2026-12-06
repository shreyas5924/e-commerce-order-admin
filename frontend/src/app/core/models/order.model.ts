/*
 * Purpose: TypeScript interfaces matching OrderResponse, OrderItemResponse, and Order request DTOs on the backend.
 * Works with: core/services/order.service.ts, core/services/order-item.service.ts, pages/orders/*, and pages/dashboard/*.
 */

export type OrderStatus = 'DRAFT' | 'CONFIRMED' | 'FULFILLED' | 'CANCELLED';

export interface OrderItem {
  orderItemId: number;
  orderId: number;
  productId: number;
  productSku: string;
  productName: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
}

export interface Order {
  orderId: number;
  orderNumber: string;
  customerId: number;
  customerCode: string;
  customerName: string;
  orderDate: string;
  orderStatus: OrderStatus;
  subtotal: number;
  taxAmount: number;
  grandTotal: number;
  confirmedAt: string | null;
  fulfilledAt: string | null;
  cancelledAt: string | null;
  items: OrderItem[];
}

export interface OrderLineRequest {
  productId: number;
  quantity: number;
}

export interface OrderCreateRequest {
  customerId: number;
  items: OrderLineRequest[];
}

export interface OrderUpdateRequest {
  customerId: number;
}

export interface OrderStatusRequest {
  status: OrderStatus;
}

export interface OrderItemCreateRequest {
  orderId: number;
  productId: number;
  quantity: number;
}

export interface OrderItemUpdateRequest {
  quantity: number;
}
