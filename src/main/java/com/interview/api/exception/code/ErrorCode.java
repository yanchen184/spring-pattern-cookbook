package com.interview.api.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Error Code Enumeration
 * Centralizes all error codes with their default messages and HTTP status mappings.
 *
 * Error Code Format: E[Category][Sequence]
 * - E1xxx: Resource errors (404)
 * - E2xxx: Validation errors (400)
 * - E3xxx: Business logic errors (422)
 * - E4xxx: Authentication errors (401)
 * - E5xxx: Authorization errors (403)
 * - E6xxx: Conflict errors (409)
 * - E7xxx: External service errors (502)
 * - E9xxx: Internal errors (500)
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ==================== Resource Errors (404) ====================
    USER_NOT_FOUND("E1001", "User not found", HttpStatus.NOT_FOUND),
    PRODUCT_NOT_FOUND("E1002", "Product not found", HttpStatus.NOT_FOUND),
    ORDER_NOT_FOUND("E1003", "Order not found", HttpStatus.NOT_FOUND),
    CATEGORY_NOT_FOUND("E1004", "Product category not found", HttpStatus.NOT_FOUND),
    RESOURCE_NOT_FOUND("E1099", "Resource not found", HttpStatus.NOT_FOUND),

    // ==================== Validation Errors (400) ====================
    INVALID_INPUT("E2001", "Invalid input", HttpStatus.BAD_REQUEST),
    INVALID_ORDER_AMOUNT("E2002", "Order amount must be positive", HttpStatus.BAD_REQUEST),
    MISSING_REQUIRED_FIELD("E2003", "Missing required field", HttpStatus.BAD_REQUEST),
    INVALID_FORMAT("E2004", "Invalid format", HttpStatus.BAD_REQUEST),
    INVALID_PARAMETER("E2005", "Invalid parameter", HttpStatus.BAD_REQUEST),
    MALFORMED_REQUEST("E2006", "Malformed request body", HttpStatus.BAD_REQUEST),

    // ==================== Business Logic Errors (422) ====================
    INSUFFICIENT_STOCK("E3001", "Insufficient stock", HttpStatus.UNPROCESSABLE_ENTITY),
    ORDER_ALREADY_CANCELLED("E3002", "Order is already cancelled", HttpStatus.UNPROCESSABLE_ENTITY),
    ORDER_ALREADY_COMPLETED("E3003", "Order is already completed", HttpStatus.UNPROCESSABLE_ENTITY),
    INVALID_ORDER_STATUS_TRANSITION("E3004", "Invalid order status transition", HttpStatus.UNPROCESSABLE_ENTITY),
    BUSINESS_RULE_VIOLATION("E3099", "Business rule violation", HttpStatus.UNPROCESSABLE_ENTITY),

    // ==================== Authentication Errors (401) ====================
    INVALID_CREDENTIALS("E4001", "Invalid credentials", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED("E4002", "Token has expired", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID("E4003", "Invalid token", HttpStatus.UNAUTHORIZED),
    AUTHENTICATION_REQUIRED("E4004", "Authentication required", HttpStatus.UNAUTHORIZED),

    // ==================== Authorization Errors (403) ====================
    ACCESS_DENIED("E5001", "Access denied", HttpStatus.FORBIDDEN),
    INSUFFICIENT_PERMISSIONS("E5002", "Insufficient permissions", HttpStatus.FORBIDDEN),
    RESOURCE_ACCESS_DENIED("E5003", "Access to this resource is denied", HttpStatus.FORBIDDEN),

    // ==================== Conflict Errors (409) ====================
    DUPLICATE_RESOURCE("E6001", "Resource already exists", HttpStatus.CONFLICT),
    DUPLICATE_USER("E6002", "User already exists", HttpStatus.CONFLICT),
    DUPLICATE_ORDER("E6003", "Duplicate order detected", HttpStatus.CONFLICT),
    OPTIMISTIC_LOCK_FAILURE("E6004", "Resource was modified by another request", HttpStatus.CONFLICT),

    // ==================== External Service Errors (502) ====================
    EXTERNAL_SERVICE_ERROR("E7001", "External service unavailable", HttpStatus.BAD_GATEWAY),
    PAYMENT_SERVICE_ERROR("E7002", "Payment service error", HttpStatus.BAD_GATEWAY),
    NOTIFICATION_SERVICE_ERROR("E7003", "Notification service error", HttpStatus.BAD_GATEWAY),
    EXTERNAL_API_TIMEOUT("E7004", "External API timeout", HttpStatus.BAD_GATEWAY),

    // ==================== Internal Errors (500) ====================
    INTERNAL_ERROR("E9001", "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
    DATABASE_ERROR("E9002", "Database error", HttpStatus.INTERNAL_SERVER_ERROR),
    UNEXPECTED_ERROR("E9099", "An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;

    /**
     * Get the HTTP status code as integer
     */
    public int getStatusCode() {
        return httpStatus.value();
    }

    /**
     * Check if this error code represents a client error (4xx)
     */
    public boolean isClientError() {
        return httpStatus.is4xxClientError();
    }

    /**
     * Check if this error code represents a server error (5xx)
     */
    public boolean isServerError() {
        return httpStatus.is5xxServerError();
    }
}
