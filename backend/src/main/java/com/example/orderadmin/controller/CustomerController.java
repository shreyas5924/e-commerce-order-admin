/*
 * Purpose: REST controller exposing CRUD and search endpoints for customers.
 * Works with: service/CustomerService.java, dto/CustomerRequest.java, dto/CustomerResponse.java, and exception/GlobalExceptionHandler.java.
 */
package com.example.orderadmin.controller;

import com.example.orderadmin.dto.CustomerRequest;
import com.example.orderadmin.dto.CustomerResponse;
import com.example.orderadmin.service.CustomerService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// @RestController handles REST HTTP requests and writes JSON responses.
// @RequestMapping sets "/api/customers" as the base path for all endpoints in this class.
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Injects CustomerService through the constructor.
     *
     * @param customerService service handling customer rules and DTO mapping
     */
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Lists all customers, or searches by name, customer code, email, or phone.
     * Request comes from: Angular customer-list page -> CustomerService.getCustomers() (or Postman)
     * API: GET /api/customers?search=
     * Calls next: CustomerService.getAllCustomers()
     * Returns: 200 OK with a list of CustomerResponse objects.
     *
     * @param search optional search text
     * @return HTTP 200 response containing matching customers
     */
    // @GetMapping maps HTTP GET "/api/customers" requests; @RequestParam reads the optional "?search=" value.
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers(
            @RequestParam(required = false) String search) {
        List<CustomerResponse> customers = customerService.getAllCustomers(search);
        return ResponseEntity.ok(customers);
    }

    /**
     * Fetches one customer by ID.
     * Request comes from: Angular customer-detail or customer-form page -> CustomerService.getCustomerById() (or Postman)
     * API: GET /api/customers/{id}
     * Calls next: CustomerService.getCustomerById()
     * Returns: 200 OK with the CustomerResponse; 404 Not Found if no customer has that ID.
     *
     * @param id customer primary key from the URL path
     * @return HTTP 200 response containing the customer
     */
    // @PathVariable binds "{id}" from the URL path to the id parameter.
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        CustomerResponse customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(customer);
    }

    /**
     * Creates a new customer from validated JSON input.
     * Request comes from: Angular customer-form page -> CustomerService.createCustomer() (or Postman)
     * API: POST /api/customers
     * Calls next: CustomerService.createCustomer()
     * Returns: 201 Created with the saved CustomerResponse;
     *          400 Bad Request on invalid fields, or 409 Conflict on duplicate customerCode or email.
     *
     * @param request validated customer fields from JSON body
     * @return HTTP 201 response containing the created customer
     */
    // @PostMapping maps HTTP POST "/api/customers" requests; @Valid checks validation rules on @RequestBody.
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse created = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Updates an existing customer's details.
     * Request comes from: Angular customer-form page -> CustomerService.updateCustomer() (or Postman)
     * API: PUT /api/customers/{id}
     * Calls next: CustomerService.updateCustomer()
     * Returns: 200 OK with the updated CustomerResponse;
     *          400 on invalid input, 404 if missing, or 409 on duplicate code/email.
     *
     * @param id customer primary key from URL path
     * @param request validated updated customer fields
     * @return HTTP 200 response containing the updated customer
     */
    // @PutMapping maps HTTP PUT "/api/customers/{id}" requests to this method.
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request) {
        CustomerResponse updated = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * Deletes a customer by ID if the customer has no orders.
     * Request comes from: Angular customer-list or customer-detail page -> CustomerService.deleteCustomer() (or Postman)
     * API: DELETE /api/customers/{id}
     * Calls next: CustomerService.deleteCustomer()
     * Returns: 204 No Content on success; 404 if missing, or 409 if the customer has placed orders.
     *
     * @param id customer primary key from URL path
     * @return HTTP 204 empty response
     */
    // @DeleteMapping maps HTTP DELETE "/api/customers/{id}" requests to this method.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
