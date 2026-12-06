/*
 * Purpose: Business rules and database coordination for customers (list, search, view, create, update, delete).
 * Works with: repository/CustomerRepository.java, controller/CustomerController.java, and exception classes.
 */
package com.example.orderadmin.service;

import com.example.orderadmin.dto.CustomerRequest;
import com.example.orderadmin.dto.CustomerResponse;
import com.example.orderadmin.entity.Customer;
import com.example.orderadmin.exception.BusinessRuleException;
import com.example.orderadmin.exception.ResourceNotFoundException;
import com.example.orderadmin.repository.CustomerRepository;
import com.example.orderadmin.repository.SalesOrderRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Service marks this class as a Spring service bean holding customer business rules.
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final SalesOrderRepository salesOrderRepository;

    /**
     * Injects CustomerRepository and SalesOrderRepository via constructor injection.
     *
     * @param customerRepository repository for reading and writing the customer table
     * @param salesOrderRepository repository used to check whether a customer has placed orders before deletion
     */
    public CustomerService(CustomerRepository customerRepository, SalesOrderRepository salesOrderRepository) {
        this.customerRepository = customerRepository;
        this.salesOrderRepository = salesOrderRepository;
    }

    /**
     * Lists all customers, or searches them by name, code, email, or phone.
     *
     * @param search optional search text
     * @return list of matching CustomerResponse DTOs ordered by full name
     */
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers(String search) {
        List<Customer> customers;
        if (search != null && !search.trim().isEmpty()) {
            customers = customerRepository.searchCustomers(search.trim());
        } else {
            customers = customerRepository.findAllByOrderByFullNameAsc();
        }

        List<CustomerResponse> responses = new ArrayList<>();
        for (int i = 0; i < customers.size(); i++) {
            responses.add(toResponse(customers.get(i)));
        }
        return responses;
    }

    /**
     * Finds one customer by ID, or throws 404 if missing.
     *
     * @param customerId primary key of the customer
     * @return CustomerResponse DTO
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long customerId) {
        Customer customer = findCustomerOrThrow(customerId);
        return toResponse(customer);
    }

    /**
     * Creates a new customer after checking that customer code and email are unique.
     *
     * @param request validated customer details
     * @return saved CustomerResponse DTO
     */
    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        String code = normalizeRequired(request.getCustomerCode(), 3, 20, "Customer code");
        String name = normalizeRequired(request.getFullName(), 2, 100, "Full name");
        String email = normalizeRequired(request.getEmail(), 3, 120, "Email");
        String phone = request.getPhone().trim();
        String billing = normalizeRequired(request.getBillingAddress(), 1, 255, "Billing address");
        String shipping = normalizeRequired(request.getShippingAddress(), 1, 255, "Shipping address");

        if (customerRepository.existsByCustomerCodeIgnoreCase(code)) {
            throw new BusinessRuleException("Customer code '" + code + "' already exists");
        }
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("Customer email '" + email + "' already exists");
        }

        Customer customer = new Customer(code, name, email, phone, billing, shipping);
        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    /**
     * Updates an existing customer's details after checking unique code and email against other rows.
     *
     * @param customerId ID of the customer to update
     * @param request validated updated customer details
     * @return updated CustomerResponse DTO
     */
    @Transactional
    public CustomerResponse updateCustomer(Long customerId, CustomerRequest request) {
        Customer existing = findCustomerOrThrow(customerId);
        String code = normalizeRequired(request.getCustomerCode(), 3, 20, "Customer code");
        String name = normalizeRequired(request.getFullName(), 2, 100, "Full name");
        String email = normalizeRequired(request.getEmail(), 3, 120, "Email");
        String phone = request.getPhone().trim();
        String billing = normalizeRequired(request.getBillingAddress(), 1, 255, "Billing address");
        String shipping = normalizeRequired(request.getShippingAddress(), 1, 255, "Shipping address");

        if (customerRepository.existsByCustomerCodeIgnoreCaseAndCustomerIdNot(code, customerId)) {
            throw new BusinessRuleException("Customer code '" + code + "' already exists");
        }
        if (customerRepository.existsByEmailIgnoreCaseAndCustomerIdNot(email, customerId)) {
            throw new BusinessRuleException("Customer email '" + email + "' already exists");
        }

        existing.setCustomerCode(code);
        existing.setFullName(name);
        existing.setEmail(email);
        existing.setPhone(phone);
        existing.setBillingAddress(billing);
        existing.setShippingAddress(shipping);

        Customer saved = customerRepository.save(existing);
        return toResponse(saved);
    }

    /**
     * Deletes a customer by ID only if the customer has no orders (FR-CUS-3).
     *
     * @param customerId ID of the customer to delete
     */
    @Transactional
    public void deleteCustomer(Long customerId) {
        Customer existing = findCustomerOrThrow(customerId);
        if (salesOrderRepository.existsByCustomerCustomerId(customerId)) {
            throw new BusinessRuleException("Customer cannot be deleted because they have existing orders");
        }
        customerRepository.delete(existing);
        customerRepository.flush();
    }

    /**
     * Looks up a Customer entity by ID or throws ResourceNotFoundException (404).
     */
    private Customer findCustomerOrThrow(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
    }

    /**
     * Trims a required text field and enforces its min/max character length after trimming.
     */
    private String normalizeRequired(String value, int min, int max, String label) {
        String trimmed = value != null ? value.trim() : "";
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new IllegalArgumentException(label + " must be between " + min + " and " + max + " characters");
        }
        return trimmed;
    }

    /**
     * Converts a Customer entity into a CustomerResponse DTO.
     */
    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getCustomerId(),
                customer.getCustomerCode(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getBillingAddress(),
                customer.getShippingAddress()
        );
    }
}
