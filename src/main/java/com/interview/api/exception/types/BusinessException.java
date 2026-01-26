package com.interview.api.exception.types;

import com.interview.api.exception.base.BaseApiException;
import com.interview.api.exception.code.ErrorCode;

import java.util.Map;

/**
 * Business Exception (HTTP 422 Unprocessable Entity)
 * Thrown when a request violates business rules or domain logic constraints.
 *
 * <p>This exception indicates that the request was syntactically correct,
 * but the server cannot process it due to business logic constraints.</p>
 *
 * <p>Usage examples:</p>
 * <pre>
 * // Insufficient stock
 * throw BusinessException.insufficientStock(productId, requested, available);
 *
 * // Order already cancelled
 * throw BusinessException.orderAlreadyCancelled(orderId);
 *
 * // Custom business rule violation
 * throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "Custom rule violated");
 * </pre>
 */
public class BusinessException extends BaseApiException {

    /**
     * Construct with error code
     *
     * @param errorCode the error code
     */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode);
    }

    /**
     * Construct with error code and message
     *
     * @param errorCode the error code
     * @param message custom message
     */
    public BusinessException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    /**
     * Construct with error code and details
     *
     * @param errorCode the error code
     * @param details additional details
     */
    public BusinessException(ErrorCode errorCode, Map<String, Object> details) {
        super(errorCode, details);
    }

    /**
     * Construct with error code, message, and details
     *
     * @param errorCode the error code
     * @param message custom message
     * @param details additional details
     */
    public BusinessException(ErrorCode errorCode, String message, Map<String, Object> details) {
        super(errorCode, message, details);
    }

    // ==================== Factory Methods ====================

    /**
     * Create exception for insufficient stock
     *
     * @param productId the product ID
     * @param requested the requested quantity
     * @param available the available quantity
     * @return BusinessException for insufficient stock
     */
    public static BusinessException insufficientStock(Long productId, int requested, int available) {
        return new BusinessException(
                ErrorCode.INSUFFICIENT_STOCK,
                String.format("Insufficient stock for product %d. Requested: %d, Available: %d",
                        productId, requested, available),
                Map.of(
                        "productId", productId,
                        "requestedQuantity", requested,
                        "availableQuantity", available
                )
        );
    }

    /**
     * Create exception for order already cancelled
     *
     * @param orderId the order ID
     * @return BusinessException for cancelled order
     */
    public static BusinessException orderAlreadyCancelled(Long orderId) {
        return new BusinessException(
                ErrorCode.ORDER_ALREADY_CANCELLED,
                String.format("Order %d is already cancelled and cannot be modified", orderId),
                Map.of("orderId", orderId)
        );
    }

    /**
     * Create exception for order already completed
     *
     * @param orderId the order ID
     * @return BusinessException for completed order
     */
    public static BusinessException orderAlreadyCompleted(Long orderId) {
        return new BusinessException(
                ErrorCode.ORDER_ALREADY_COMPLETED,
                String.format("Order %d is already completed and cannot be modified", orderId),
                Map.of("orderId", orderId)
        );
    }

    /**
     * Create exception for invalid order status transition
     *
     * @param orderId the order ID
     * @param currentStatus current order status
     * @param targetStatus target order status
     * @return BusinessException for invalid status transition
     */
    public static BusinessException invalidOrderStatusTransition(
            Long orderId, String currentStatus, String targetStatus) {
        return new BusinessException(
                ErrorCode.INVALID_ORDER_STATUS_TRANSITION,
                String.format("Cannot change order %d status from %s to %s",
                        orderId, currentStatus, targetStatus),
                Map.of(
                        "orderId", orderId,
                        "currentStatus", currentStatus,
                        "targetStatus", targetStatus
                )
        );
    }

    /**
     * Create generic business rule violation exception
     *
     * @param ruleName the name of the violated rule
     * @param message description of the violation
     * @return BusinessException for rule violation
     */
    public static BusinessException ruleViolation(String ruleName, String message) {
        return new BusinessException(
                ErrorCode.BUSINESS_RULE_VIOLATION,
                message,
                Map.of("rule", ruleName)
        );
    }

    /**
     * Create generic business rule violation exception with details
     *
     * @param ruleName the name of the violated rule
     * @param message description of the violation
     * @param details additional details
     * @return BusinessException for rule violation
     */
    public static BusinessException ruleViolation(String ruleName, String message, Map<String, Object> details) {
        Map<String, Object> allDetails = new java.util.HashMap<>(details);
        allDetails.put("rule", ruleName);
        return new BusinessException(
                ErrorCode.BUSINESS_RULE_VIOLATION,
                message,
                allDetails
        );
    }
}
