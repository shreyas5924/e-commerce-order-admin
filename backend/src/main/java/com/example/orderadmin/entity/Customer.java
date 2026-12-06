/*
 * Purpose: JPA entity representing the 'customer' table in MySQL.
 * Works with: repository/CustomerRepository.java, service/CustomerService.java, and database/schema.sql.
 */
package com.example.orderadmin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// @Entity maps this class to the 'customer' table in MySQL.
@Entity
@Table(name = "customer")
public class Customer {

    // @Id and @GeneratedValue let MySQL AUTO_INCREMENT assign customer_id.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "customer_code", nullable = false, unique = true, length = 20)
    private String customerCode;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "phone", nullable = false, length = 10)
    private String phone;

    @Column(name = "billing_address", nullable = false, length = 255)
    private String billingAddress;

    @Column(name = "shipping_address", nullable = false, length = 255)
    private String shippingAddress;

    /**
     * Default no-argument constructor required by JPA/Hibernate.
     */
    public Customer() {
    }

    /**
     * Creates a Customer with all required contact and address details.
     *
     * @param customerCode unique customer code
     * @param fullName customer full name
     * @param email unique email address
     * @param phone 10-digit phone number
     * @param billingAddress billing address
     * @param shippingAddress shipping address
     */
    public Customer(
            String customerCode,
            String fullName,
            String email,
            String phone,
            String billingAddress,
            String shippingAddress) {
        this.customerCode = customerCode;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.billingAddress = billingAddress;
        this.shippingAddress = shippingAddress;
    }

    /**
     * Returns the customer primary key.
     */
    public Long getCustomerId() {
        return customerId;
    }

    /**
     * Sets the customer primary key.
     */
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    /**
     * Returns the unique customer code.
     */
    public String getCustomerCode() {
        return customerCode;
    }

    /**
     * Sets the unique customer code.
     */
    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    /**
     * Returns the customer full name.
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Sets the customer full name.
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Returns the unique customer email.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the unique customer email.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the 10-digit phone number.
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the 10-digit phone number.
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Returns the billing address.
     */
    public String getBillingAddress() {
        return billingAddress;
    }

    /**
     * Sets the billing address.
     */
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }

    /**
     * Returns the shipping address.
     */
    public String getShippingAddress() {
        return shippingAddress;
    }

    /**
     * Sets the shipping address.
     */
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
}
