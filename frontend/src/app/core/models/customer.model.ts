/*
 * Purpose: TypeScript interfaces matching CustomerResponse and CustomerRequest from the Spring Boot backend.
 * Works with: core/services/customer.service.ts and pages/customers/*.
 */

export interface Customer {
  customerId: number;
  customerCode: string;
  fullName: string;
  email: string;
  phone: string;
  billingAddress: string;
  shippingAddress: string;
}

export interface CustomerRequest {
  customerCode: string;
  fullName: string;
  email: string;
  phone: string;
  billingAddress: string;
  shippingAddress: string;
}
