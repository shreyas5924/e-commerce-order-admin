/*
 * Purpose: Standard JSON error structure returned when any API request fails (400, 404, 409, or 500).
 * Works with: exception/GlobalExceptionHandler.java (builds this object) and frontend/src/app/core/error-message.ts (reads it).
 */
package com.example.orderadmin.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class ApiError {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private Map<String, String> fieldErrors;

    /**
     * Creates an empty ApiError with the current timestamp and an empty field-error map.
     */
    public ApiError() {
        this.timestamp = LocalDateTime.now();
        this.fieldErrors = new LinkedHashMap<>();
    }

    /**
     * Creates an ApiError populated with HTTP status details and optional field-level validation errors.
     *
     * @param status HTTP status code (for example 400, 404, 409, or 500)
     * @param error short HTTP reason phrase (for example "Bad Request")
     * @param message human-readable explanation of what failed
     * @param fieldErrors map of field names to validation error messages (empty when not applicable)
     */
    public ApiError(int status, String error, String message, Map<String, String> fieldErrors) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        if (fieldErrors != null) {
            this.fieldErrors = fieldErrors;
        } else {
            this.fieldErrors = new LinkedHashMap<>();
        }
    }

    /**
     * Returns the date and time when the error response was created.
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the error response timestamp.
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Returns the numeric HTTP status code.
     */
    public int getStatus() {
        return status;
    }

    /**
     * Sets the numeric HTTP status code.
     */
    public void setStatus(int status) {
        this.status = status;
    }

    /**
     * Returns the HTTP error name (for example "Bad Request" or "Conflict").
     */
    public String getError() {
        return error;
    }

    /**
     * Sets the HTTP error name.
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * Returns the readable error message shown to staff or Postman users.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the readable error message.
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Returns the map of field-specific validation messages.
     */
    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    /**
     * Sets the map of field-specific validation messages.
     */
    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }
}
