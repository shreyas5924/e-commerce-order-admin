/*
 * Purpose: TypeScript interface matching DashboardResponse from the Spring Boot backend.
 * Works with: core/services/dashboard.service.ts and pages/dashboard/dashboard.ts.
 */
import { Order } from './order.model';

export interface DashboardSummary {
  totalCategories: number;
  activeProducts: number;
  totalCustomers: number;
  draftOrders: number;
  confirmedOrders: number;
  fulfilledOrders: number;
  cancelledOrders: number;
  totalSales: number;
  delayedOrders: number;
  recentOrders: Order[];
}
