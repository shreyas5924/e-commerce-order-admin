/*
 * Purpose: Exception thrown when a requested category, product, customer, order, or order item ID does not exist.
 * Works with: service/* classes (throw this exception) and exception/GlobalExceptionHandler.java (turns it into HTTP 404).
 */
package com.example.orderadmin.exception;

public class ResourceNotFoundException extends RuntimeException {

    /**
     * Creates a ResourceNotFoundException with a clear message identifying the missing record.
     *
     * @param message explanation of which record could not be found
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
