/*
 * Purpose: Response DTO returned by Customer API endpoints so the Customer entity is never returned directly.
 * Works with: service/CustomerService.java and controller/CustomerController.java.
 */
package com.example.orderadmin.dto;

public class CustomerResponse {

    private Long customerId;
    private String customerCode;
    private String fullName;
    private String email;
    private String phone;
    private String billingAddress;
    private String shippingAddress;

    /**
     * Default constructor.
     */
    public CustomerResponse() {
    }

    /**
     * Creates a CustomerResponse with all fields copied from a Customer entity.
     */
    public CustomerResponse(
            Long customerId,
            String customerCode,
            String fullName,
            String email,
            String phone,
            String billingAddress,
            String shippingAddress) {
        this.customerId = customerId;
        this.customerCode = customerCode;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.billingAddress = billingAddress;
        this.shippingAddress = shippingAddress;
    }

    /**
     * Returns the customer ID.
     */
    public Long getCustomerId() {
        return customerId;
    }

    /**
     * Sets the customer ID.
     */
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    /**
     * Returns the customer code.
     */
    public String getCustomerCode() {
        return customerCode;
    }

    /**
     * Sets the customer code.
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
     * Returns the customer email.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the customer email.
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
