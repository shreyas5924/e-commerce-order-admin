/*
 * Purpose: Request DTO used when creating or updating a customer via JSON.
 * Works with: controller/CustomerController.java (@Valid) and service/CustomerService.java.
 */
package com.example.orderadmin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerRequest {

    @NotBlank(message = "Customer code is required")
    @Size(min = 3, max = 20, message = "Customer code must be between 3 and 20 characters")
    private String customerCode;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email address")
    @Size(max = 120, message = "Email must be 120 characters or less")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
    private String phone;

    @NotBlank(message = "Billing address is required")
    @Size(max = 255, message = "Billing address must be 255 characters or less")
    private String billingAddress;

    @NotBlank(message = "Shipping address is required")
    @Size(max = 255, message = "Shipping address must be 255 characters or less")
    private String shippingAddress;

    /**
     * Default constructor used by Jackson when reading JSON input.
     */
    public CustomerRequest() {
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
     * Returns the email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email address.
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
