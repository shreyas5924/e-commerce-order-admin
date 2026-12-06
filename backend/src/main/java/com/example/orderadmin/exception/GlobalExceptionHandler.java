/*
 * Purpose: Converts exceptions thrown anywhere in controllers or services into consistent ApiError JSON responses.
 * Works with: exception/ApiError.java, ResourceNotFoundException.java, BusinessRuleException.java, and all controller/* classes.
 */
package com.example.orderadmin.exception;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

// @RestControllerAdvice intercepts exceptions across all @RestController classes and writes JSON responses.
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles Bean Validation failures (@Valid) on request bodies and collects every invalid field message.
     *
     * @param ex exception containing all field validation errors from Spring Validation
     * @return HTTP 400 Bad Request with fieldErrors populated
     */
    // @ExceptionHandler tells Spring which exception type this method handles.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationError(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        List<FieldError> errors = ex.getBindingResult().getFieldErrors();

        for (int i = 0; i < errors.size(); i++) {
            FieldError fieldError = errors.get(i);
            // Keep the first error message if a field triggers multiple validation rules.
            if (!fieldErrors.containsKey(fieldError.getField())) {
                fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
            }
        }

        ApiError body = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Validation failed",
                fieldErrors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Handles malformed JSON payloads, bad query parameter types (e.g. invalid date), or explicit bad-input arguments.
     *
     * @param ex exception describing the malformed or invalid request input
     * @return HTTP 400 Bad Request with a readable error message
     */
    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        IllegalArgumentException.class
    })
    public ResponseEntity<ApiError> handleBadRequest(Exception ex) {
        String message = "Invalid request input";
        if (ex instanceof IllegalArgumentException && ex.getMessage() != null && !ex.getMessage().isBlank()) {
            message = ex.getMessage();
        } else if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            message = "Invalid value for parameter '" + mismatch.getName() + "'";
        } else if (ex instanceof HttpMessageNotReadableException) {
            message = "Malformed JSON request body";
        }

        ApiError body = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                message,
                new LinkedHashMap<>()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Handles missing database records (thrown by services) and unknown endpoint paths.
     *
     * @param ex ResourceNotFoundException or NoResourceFoundException
     * @return HTTP 404 Not Found
     */
    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ApiError> handleNotFound(Exception ex) {
        String message = ex.getMessage();
        if (ex instanceof NoResourceFoundException) {
            message = "Endpoint not found";
        }

        ApiError body = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                message,
                new LinkedHashMap<>()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /**
     * Handles domain conflicts such as duplicate records, insufficient stock, deleting in-use records,
     * or illegal order status changes.
     *
     * @param ex BusinessRuleException thrown by a service class
     * @return HTTP 409 Conflict
     */
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> handleBusinessRule(BusinessRuleException ex) {
        ApiError body = new ApiError(
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                ex.getMessage(),
                new LinkedHashMap<>()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    /**
     * Maps database unique-constraint and foreign-key violations from MySQL to HTTP 409 Conflict
     * instead of letting them fail as 500 Internal Server Error.
     *
     * @param ex DataIntegrityViolationException raised by Spring Data JPA / JDBC
     * @return HTTP 409 Conflict with a readable message
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDatabaseConflict(DataIntegrityViolationException ex) {
        String rawMessage = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : "";
        String message = "Operation conflicts with existing data";

        if (rawMessage != null) {
            String lower = rawMessage.toLowerCase();
            if (lower.contains("uq_category_name")) {
                message = "Category name already exists";
            } else if (lower.contains("uq_product_sku")) {
                message = "Product SKU already exists";
            } else if (lower.contains("uq_customer_code")) {
                message = "Customer code already exists";
            } else if (lower.contains("uq_customer_email")) {
                message = "Customer email already exists";
            } else if (lower.contains("uq_order_item_order_product")) {
                message = "Product is already in this order";
            } else if (lower.contains("duplicate entry")) {
                message = "Duplicate value already exists";
            } else if (lower.contains("foreign key constraint fails")) {
                message = "Record cannot be deleted because it is referenced by another record";
            }
        }

        ApiError body = new ApiError(
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                message,
                new LinkedHashMap<>()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    /**
     * Catches any unexpected server error and returns HTTP 500 without exposing internal stack traces.
     *
     * @param ex unexpected exception
     * @return HTTP 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
        ApiError body = new ApiError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "An unexpected error occurred",
                new LinkedHashMap<>()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
