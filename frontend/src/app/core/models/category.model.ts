/*
 * Purpose: TypeScript interfaces matching CategoryResponse and CategoryRequest from the Spring Boot backend.
 * Works with: core/services/category.service.ts and pages/categories/*.
 */

export interface Category {
  categoryId: number;
  categoryName: string;
  description: string | null;
  active: boolean;
}

export interface CategoryRequest {
  categoryName: string;
  description: string | null;
  active: boolean;
}
