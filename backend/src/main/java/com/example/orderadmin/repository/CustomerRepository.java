/*
 * Purpose: Spring Data JPA repository for reading and writing rows in the 'customer' table.
 * Works with: entity/Customer.java and service/CustomerService.java.
 */
package com.example.orderadmin.repository;

import com.example.orderadmin.entity.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Lists all customers sorted alphabetically by full name.
     * Used by: CustomerService.getAllCustomers() -> reads the 'customer' table.
     *
     * @return all customers ordered by fullName ascending
     */
    List<Customer> findAllByOrderByFullNameAsc();

    /**
     * Searches customers by partial full name, customer code, email, or phone number.
     * Uses @Query because a 4-field OR derived method name would be too long to read easily.
     * Used by: CustomerService.getAllCustomers() -> reads the 'customer' table.
     *
     * @param search search text typed by staff
     * @return matching customers ordered by fullName ascending
     */
    // @Query runs a JPQL search across fullName, customerCode, email, and phone.
    @Query("SELECT c FROM Customer c "
            + "WHERE LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR c.phone LIKE CONCAT('%', :search, '%') "
            + "ORDER BY c.fullName ASC")
    List<Customer> searchCustomers(@Param("search") String search);

    /**
     * Checks whether a customer code is already taken (case-insensitive).
     * Used by: CustomerService.createCustomer() -> reads the 'customer' table.
     */
    boolean existsByCustomerCodeIgnoreCase(String customerCode);

    /**
     * Checks whether another customer already uses this customer code.
     * Used by: CustomerService.updateCustomer() -> reads the 'customer' table.
     */
    boolean existsByCustomerCodeIgnoreCaseAndCustomerIdNot(String customerCode, Long customerId);

    /**
     * Checks whether an email address is already registered (case-insensitive).
     * Used by: CustomerService.createCustomer() -> reads the 'customer' table.
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Checks whether another customer already uses this email address.
     * Used by: CustomerService.updateCustomer() -> reads the 'customer' table.
     */
    boolean existsByEmailIgnoreCaseAndCustomerIdNot(String email, Long customerId);
}
