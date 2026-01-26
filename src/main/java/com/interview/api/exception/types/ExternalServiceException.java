package com.interview.api.exception.types;

import java.util.Map;

/**
 * External Service Exception
 * Thrown when an external service or API fails to respond properly.
 *
 * <p>Common scenarios include:</p>
 * <ul>
 *   <li>External API is unavailable</li>
 *   <li>Payment gateway errors</li>
 *   <li>Third-party service timeouts</li>
 *   <li>Integration failures</li>
 * </ul>
 */
public class ExternalServiceException extends RuntimeException {

    private final String serviceName;
    private final int statusCode;
    private final Map<String, Object> details;

    public ExternalServiceException(String message) {
        super(message);
        this.serviceName = null;
        this.statusCode = 502;
        this.details = null;
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
        this.serviceName = null;
        this.statusCode = 502;
        this.details = null;
    }

    public ExternalServiceException(String serviceName, String message) {
        super(message);
        this.serviceName = serviceName;
        this.statusCode = 502;
        this.details = null;
    }

    public ExternalServiceException(String serviceName, String message, Throwable cause) {
        super(message, cause);
        this.serviceName = serviceName;
        this.statusCode = 502;
        this.details = null;
    }

    public ExternalServiceException(String serviceName, int statusCode, String message) {
        super(message);
        this.serviceName = serviceName;
        this.statusCode = statusCode;
        this.details = null;
    }

    public ExternalServiceException(String serviceName, int statusCode, String message, Map<String, Object> details) {
        super(message);
        this.serviceName = serviceName;
        this.statusCode = statusCode;
        this.details = details;
    }

    public String getServiceName() {
        return serviceName;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public Map<String, Object> getDetails() {
        return details;
    }

    // ==================== Factory Methods ====================

    /**
     * Create exception for service unavailable
     */
    public static ExternalServiceException serviceUnavailable(String serviceName) {
        return new ExternalServiceException(
                serviceName,
                String.format("External service '%s' is currently unavailable", serviceName)
        );
    }

    /**
     * Create exception for service unavailable with cause
     */
    public static ExternalServiceException serviceUnavailable(String serviceName, Throwable cause) {
        return new ExternalServiceException(
                serviceName,
                String.format("External service '%s' is currently unavailable: %s",
                        serviceName, cause.getMessage()),
                cause
        );
    }

    /**
     * Create exception for service timeout
     */
    public static ExternalServiceException timeout(String serviceName, long timeoutMs) {
        return new ExternalServiceException(
                serviceName,
                String.format("External service '%s' timed out after %d ms", serviceName, timeoutMs)
        );
    }

    /**
     * Create exception for service timeout with cause
     */
    public static ExternalServiceException timeout(String serviceName, long timeoutMs, Throwable cause) {
        return new ExternalServiceException(
                serviceName,
                String.format("External service '%s' timed out after %d ms", serviceName, timeoutMs),
                cause
        );
    }

    /**
     * Create exception for external API error with status code
     */
    public static ExternalServiceException apiError(String serviceName, int statusCode, String errorMessage) {
        return new ExternalServiceException(
                serviceName,
                statusCode,
                String.format("External service '%s' returned error (HTTP %d): %s",
                        serviceName, statusCode, errorMessage)
        );
    }
}
