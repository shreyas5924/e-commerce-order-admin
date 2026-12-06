/*
 * Purpose: Sends HTTP requests for categories between Angular category pages and Spring Boot CategoryController.
 * Works with: core/api-url.ts, core/models/category.model.ts, pages/categories/*, and backend CategoryController.java.
 */
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-url';
import { Category, CategoryRequest } from '../models/category.model';

@Injectable({
  providedIn: 'root'
})
export class CategoryService {
  private readonly url = `${API_URL}/categories`;

  constructor(private http: HttpClient) {}

  /**
   * Loads all categories, or filters them by name when search text is entered.
   * Called by: CategoryList.loadCategories() (and ProductList / ProductForm in Task 12)
   * Calls: GET http://localhost:8080/api/categories?search=... -> CategoryController.getAllCategories()
   */
  getCategories(search = ''): Observable<Category[]> {
    let params = new HttpParams();
    const trimmed = search.trim();
    if (trimmed.length > 0) {
      params = params.set('search', trimmed);
    }
    return this.http.get<Category[]>(this.url, { params });
  }

  /**
   * Loads one category by ID.
   * Called by: CategoryDetail.loadCategory() and CategoryForm.loadCategory()
   * Calls: GET http://localhost:8080/api/categories/{id} -> CategoryController.getCategoryById()
   */
  getCategoryById(id: number): Observable<Category> {
    return this.http.get<Category>(`${this.url}/${id}`);
  }

  /**
   * Sends a new category to the backend.
   * Called by: CategoryForm.saveCategory() in pages/categories/category-form/category-form.ts
   * Calls: POST http://localhost:8080/api/categories -> CategoryController.createCategory()
   */
  createCategory(request: CategoryRequest): Observable<Category> {
    return this.http.post<Category>(this.url, request);
  }

  /**
   * Updates or deactivates an existing category on the backend.
   * Called by: CategoryForm.saveCategory(), CategoryList.confirmAction(), and CategoryDetail.confirmAction()
   * Calls: PUT http://localhost:8080/api/categories/{id} -> CategoryController.updateCategory()
   */
  updateCategory(id: number, request: CategoryRequest): Observable<Category> {
    return this.http.put<Category>(`${this.url}/${id}`, request);
  }

  /**
   * Deletes an empty category on the backend.
   * Called by: CategoryList.confirmAction() and CategoryDetail.confirmAction()
   * Calls: DELETE http://localhost:8080/api/categories/{id} -> CategoryController.deleteCategory()
   */
  deleteCategory(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
