/*
 * Purpose: TypeScript interfaces matching ProductResponse and ProductRequest from the Spring Boot backend.
 * Works with: core/services/product.service.ts and pages/products/*.
 */

export interface Product {
  productId: number;
  sku: string;
  productName: string;
  categoryId: number;
  categoryName: string;
  unitPrice: number;
  stockQuantity: number;
  description: string | null;
  active: boolean;
}

export interface ProductRequest {
  sku: string;
  productName: string;
  categoryId: number;
  unitPrice: number;
  stockQuantity: number;
  description: string | null;
  active: boolean;
}
