package com.interview.api.exception.types;

import com.interview.api.exception.base.BaseApiException;
import com.interview.api.exception.code.ErrorCode;

import java.util.Map;

/**
 * External Service Exception (HTTP 502 Bad Gateway)
 * Thrown when an external service or API fails to respond properly.
 *
 * <p>Common scenarios include:</p>
 * <ul>
 *   <li>External API is unavailable</li>
 *   <li>Payment gateway errors</li>
 *   <li>Third-party service timeouts</li>
 *   <li>Integration failures</li>
 * </ul>
 *
 * <p>Usage examples:</p>
 * <pre>
 * // Generic external service error
 * throw ExternalServiceException.serviceUnavailable("PaymentGateway");
 *
 * // Payment service error
 * throw ExternalServiceException.paymentError("Transaction declined by bank");
 *
 * // Timeout error
 * throw ExternalServiceException.timeout("InventoryService", 5000);
 * </pre>
 */
public class ExternalServiceException extends BaseApiException {

    /**
     * Construct with error code
     *
     * @param errorCode the error code
     */
    public ExternalServiceException(ErrorCode errorCode) {
        super(errorCode);
    }

    /**
     * Construct with error code and message
     *
     * @param errorCode the error code
     * @param message custom message
     */
    public ExternalServiceException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    /**
     * Construct with error code and details
     *
     * @param errorCode the error code
     * @param details additional details
     */
    public ExternalServiceException(ErrorCode errorCode, Map<String, Object> details) {
        super(errorCode, details);
    }

    /**
     * Construct with error code, message, and details
     *
     * @param errorCode the error code
     * @param message custom message
     * @param details additional details
     */
    public ExternalServiceException(ErrorCode errorCode, String message, Map<String, Object> details) {
        super(errorCode, message, details);
    }

    /**
     * Construct with error code, message, details, and cause
     *
     * @param errorCode the error code
     * @param message custom message
     * @param details additional details
     * @param cause the underlying cause
     */
    public ExternalServiceException(ErrorCode errorCode, String message,
                                    Map<String, Object> details, Throwable cause) {
        super(errorCode, message, details, cause);
    }

    // ==================== Factory Methods ====================

    /**
     * Create exception for service unavailable
     *
     * @param serviceName the name of the unavailable service
     * @return ExternalServiceException for service unavailable
     */
    public static ExternalServiceException serviceUnavailable(String serviceName) {
        return new ExternalServiceException(
                ErrorCode.EXTERNAL_SERVICE_ERROR,
                String.format("External service '%s' is currently unavailable", serviceName),
                Map.of("serviceName", serviceName)
        );
    }

    /**
     * Create exception for service unavailable with cause
     *
     * @param serviceName the name of the unavailable service
     * @param cause the underlying exception
     * @return ExternalServiceException for service unavailable
     */
    public static ExternalServiceException serviceUnavailable(String serviceName, Throwable cause) {
        return new ExternalServiceException(
                ErrorCode.EXTERNAL_SERVICE_ERROR,
                String.format("External service '%s' is currently unavailable: %s",
                        serviceName, cause.getMessage()),
                Map.of("serviceName", serviceName),
                cause
        );
    }

    /**
     * Create exception for payment service error
     *
     * @param reason the reason for payment failure
     * @return ExternalServiceException for payment error
     */
    public static ExternalServiceException paymentError(String reason) {
        return new ExternalServiceException(
                ErrorCode.PAYMENT_SERVICE_ERROR,
                String.format("Payment processing failed: %s", reason),
                Map.of("reason", reason)
        );
    }

    /**
     * Create exception for payment service error with transaction details
     *
     * @param reason the reason for payment failure
     * @param transactionId the transaction identifier
     * @return ExternalServiceException for payment error
     */
    public static ExternalServiceException paymentError(String reason, String transactionId) {
        return new ExternalServiceException(
                ErrorCode.PAYMENT_SERVICE_ERROR,
                String.format("Payment processing failed: %s", reason),
                Map.of(
                        "reason", reason,
                        "transactionId", transactionId
                )
        );
    }

    /**
     * Create exception for notification service error
     *
     * @param reason the reason for notification failure
     * @return ExternalServiceException for notification error
     */
    public static ExternalServiceException notificationError(String reason) {
        return new ExternalServiceException(
                ErrorCode.NOTIFICATION_SERVICE_ERROR,
                String.format("Notification service failed: %s", reason),
                Map.of("reason", reason)
        );
    }

    /**
     * Create exception for service timeout
     *
     * @param serviceName the name of the service that timed out
     * @param timeoutMs the timeout value in milliseconds
     * @return ExternalServiceException for timeout
     */
    public static ExternalServiceException timeout(String serviceName, long timeoutMs) {
        return new ExternalServiceException(
                ErrorCode.EXTERNAL_API_TIMEOUT,
                String.format("External service '%s' timed out after %d ms", serviceName, timeoutMs),
                Map.of(
                        "serviceName", serviceName,
                        "timeoutMs", timeoutMs
                )
        );
    }

    /**
     * Create exception for service timeout with cause
     *
     * @param serviceName the name of the service that timed out
     * @param timeoutMs the timeout value in milliseconds
     * @param cause the underlying timeout exception
     * @return ExternalServiceException for timeout
     */
    public static ExternalServiceException timeout(String serviceName, long timeoutMs, Throwable cause) {
        return new ExternalServiceException(
                ErrorCode.EXTERNAL_API_TIMEOUT,
                String.format("External service '%s' timed out after %d ms", serviceName, timeoutMs),
                Map.of(
                        "serviceName", serviceName,
                        "timeoutMs", timeoutMs
                ),
                cause
        );
    }

    /**
     * Create exception for external API error with status code
     *
     * @param serviceName the name of the service
     * @param statusCode the HTTP status code returned
     * @param errorMessage the error message from the service
     * @return ExternalServiceException for API error
     */
    public static ExternalServiceException apiError(String serviceName, int statusCode, String errorMessage) {
        return new ExternalServiceException(
                ErrorCode.EXTERNAL_SERVICE_ERROR,
                String.format("External service '%s' returned error (HTTP %d): %s",
                        serviceName, statusCode, errorMessage),
                Map.of(
                        "serviceName", serviceName,
                        "statusCode", statusCode,
                        "errorMessage", errorMessage
                )
        );
    }
}
