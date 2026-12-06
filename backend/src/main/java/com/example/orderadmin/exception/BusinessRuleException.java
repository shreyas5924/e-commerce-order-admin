/*
 * Purpose: Exception thrown when an operation breaks a business rule (duplicate value, record in use, low stock, or illegal status change).
 * Works with: service/* classes (throw this exception) and exception/GlobalExceptionHandler.java (turns it into HTTP 409).
 */
package com.example.orderadmin.exception;

public class BusinessRuleException extends RuntimeException {

    /**
     * Creates a BusinessRuleException explaining which business rule prevented the action.
     *
     * @param message clear reason for the conflict (HTTP 409)
     */
    public BusinessRuleException(String message) {
        super(message);
    }
}
