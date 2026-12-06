/*
 * Purpose: Sends HTTP requests for customers between Angular pages and Spring Boot CustomerController.
 * Works with: core/api-url.ts, core/models/customer.model.ts, pages/customers/*, pages/orders/*, and backend CustomerController.java.
 */
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api-url';
import { Customer, CustomerRequest } from '../models/customer.model';

@Injectable({
  providedIn: 'root'
})
export class CustomerService {
  private readonly url = `${API_URL}/customers`;

  constructor(private http: HttpClient) {}

  /**
   * Lists all customers, or searches them by name, code, email, or phone.
   * Called by: CustomerList.loadCustomers(), OrderCreate.loadDropdowns(), and OrderDetail.loadDropdowns()
   * Calls: GET http://localhost:8080/api/customers?search=... -> CustomerController.getAllCustomers()
   */
  getCustomers(search = ''): Observable<Customer[]> {
    let params = new HttpParams();
    const trimmed = search.trim();
    if (trimmed.length > 0) {
      params = params.set('search', trimmed);
    }
    return this.http.get<Customer[]>(this.url, { params });
  }

  /**
   * Loads one customer by ID.
   * Called by: CustomerDetail.loadCustomer() and CustomerForm.loadCustomer()
   * Calls: GET http://localhost:8080/api/customers/{id} -> CustomerController.getCustomerById()
   */
  getCustomerById(id: number): Observable<Customer> {
    return this.http.get<Customer>(`${this.url}/${id}`);
  }

  /**
   * Sends a new customer to the backend.
   * Called by: CustomerForm.saveCustomer()
   * Calls: POST http://localhost:8080/api/customers -> CustomerController.createCustomer()
   */
  createCustomer(request: CustomerRequest): Observable<Customer> {
    return this.http.post<Customer>(this.url, request);
  }

  /**
   * Updates an existing customer on the backend.
   * Called by: CustomerForm.saveCustomer()
   * Calls: PUT http://localhost:8080/api/customers/{id} -> CustomerController.updateCustomer()
   */
  updateCustomer(id: number, request: CustomerRequest): Observable<Customer> {
    return this.http.put<Customer>(`${this.url}/${id}`, request);
  }

  /**
   * Deletes a customer who has no orders.
   * Called by: CustomerList.confirmDelete() and CustomerDetail.confirmDelete()
   * Calls: DELETE http://localhost:8080/api/customers/{id} -> CustomerController.deleteCustomer()
   */
  deleteCustomer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
