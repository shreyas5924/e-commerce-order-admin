/*
 * Purpose: Sends HTTP requests for products between Angular pages and Spring Boot ProductController.
 * Works with: core/api-url.ts, core/models/product.model.ts, pages/products/*, pages/orders/*, and backend ProductController.java.
 */
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-url';
import { Product, ProductRequest } from '../models/product.model';

@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private readonly url = `${API_URL}/products`;

  constructor(private http: HttpClient) {}

  /**
   * Lists products filtered optionally by name/SKU search text and/or category ID.
   * Called by: ProductList.loadProducts(), OrderCreate.loadDropdowns(), and OrderDetail.loadDropdowns()
   * Calls: GET http://localhost:8080/api/products?search=&categoryId= -> ProductController.getAllProducts()
   */
  getProducts(search = '', categoryId: number | null = null): Observable<Product[]> {
    let params = new HttpParams();
    const trimmed = search.trim();
    if (trimmed.length > 0) {
      params = params.set('search', trimmed);
    }
    if (categoryId !== null) {
      params = params.set('categoryId', String(categoryId));
    }
    return this.http.get<Product[]>(this.url, { params });
  }

  /**
   * Loads one product by ID.
   * Called by: ProductDetail.loadProduct() and ProductForm.loadProduct()
   * Calls: GET http://localhost:8080/api/products/{id} -> ProductController.getProductById()
   */
  getProductById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.url}/${id}`);
  }

  /**
   * Sends a new product to the backend.
   * Called by: ProductForm.saveProduct()
   * Calls: POST http://localhost:8080/api/products -> ProductController.createProduct()
   */
  createProduct(request: ProductRequest): Observable<Product> {
    return this.http.post<Product>(this.url, request);
  }

  /**
   * Updates or deactivates an existing product on the backend.
   * Called by: ProductForm.saveProduct(), ProductList.confirmAction(), and ProductDetail.confirmAction()
   * Calls: PUT http://localhost:8080/api/products/{id} -> ProductController.updateProduct()
   */
  updateProduct(id: number, request: ProductRequest): Observable<Product> {
    return this.http.put<Product>(`${this.url}/${id}`, request);
  }

  /**
   * Deletes an unused product on the backend.
   * Called by: ProductList.confirmAction() and ProductDetail.confirmAction()
   * Calls: DELETE http://localhost:8080/api/products/{id} -> ProductController.deleteProduct()
   */
  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
