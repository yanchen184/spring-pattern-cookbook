package com.interview.api.exception.types;

import com.interview.api.exception.base.BaseApiException;
import com.interview.api.exception.code.ErrorCode;

import java.util.Map;

/**
 * Resource Not Found Exception (HTTP 404)
 * Thrown when a requested resource does not exist in the system.
 *
 * <p>Usage examples:</p>
 * <pre>
 * // Using specific error code
 * throw new ResourceNotFoundException(ErrorCode.USER_NOT_FOUND, Map.of("userId", userId));
 *
 * // Using factory methods
 * throw ResourceNotFoundException.user(userId);
 * throw ResourceNotFoundException.product(productId);
 * throw ResourceNotFoundException.order(orderId);
 * </pre>
 */
public class ResourceNotFoundException extends BaseApiException {

    /**
     * Construct with error code
     *
     * @param errorCode the error code (should be a 404-related code)
     */
    public ResourceNotFoundException(ErrorCode errorCode) {
        super(errorCode);
    }

    /**
     * Construct with error code and custom message
     *
     * @param errorCode the error code
     * @param message custom error message
     */
    public ResourceNotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    /**
     * Construct with error code and details
     *
     * @param errorCode the error code
     * @param details additional details about the missing resource
     */
    public ResourceNotFoundException(ErrorCode errorCode, Map<String, Object> details) {
        super(errorCode, details);
    }

    /**
     * Construct with error code, custom message, and details
     *
     * @param errorCode the error code
     * @param message custom error message
     * @param details additional details
     */
    public ResourceNotFoundException(ErrorCode errorCode, String message, Map<String, Object> details) {
        super(errorCode, message, details);
    }

    // ==================== Factory Methods ====================

    /**
     * Create exception for user not found
     *
     * @param userId the user ID that was not found
     * @return ResourceNotFoundException for user
     */
    public static ResourceNotFoundException user(Long userId) {
        return new ResourceNotFoundException(
                ErrorCode.USER_NOT_FOUND,
                String.format("User not found with ID: %d", userId),
                Map.of("userId", userId)
        );
    }

    /**
     * Create exception for user not found by username
     *
     * @param username the username that was not found
     * @return ResourceNotFoundException for user
     */
    public static ResourceNotFoundException userByUsername(String username) {
        return new ResourceNotFoundException(
                ErrorCode.USER_NOT_FOUND,
                String.format("User not found with username: %s", username),
                Map.of("username", username)
        );
    }

    /**
     * Create exception for product not found
     *
     * @param productId the product ID that was not found
     * @return ResourceNotFoundException for product
     */
    public static ResourceNotFoundException product(Long productId) {
        return new ResourceNotFoundException(
                ErrorCode.PRODUCT_NOT_FOUND,
                String.format("Product not found with ID: %d", productId),
                Map.of("productId", productId)
        );
    }

    /**
     * Create exception for order not found
     *
     * @param orderId the order ID that was not found
     * @return ResourceNotFoundException for order
     */
    public static ResourceNotFoundException order(Long orderId) {
        return new ResourceNotFoundException(
                ErrorCode.ORDER_NOT_FOUND,
                String.format("Order not found with ID: %d", orderId),
                Map.of("orderId", orderId)
        );
    }

    /**
     * Create exception for category not found
     *
     * @param categoryId the category ID that was not found
     * @return ResourceNotFoundException for category
     */
    public static ResourceNotFoundException category(Long categoryId) {
        return new ResourceNotFoundException(
                ErrorCode.CATEGORY_NOT_FOUND,
                String.format("Product category not found with ID: %d", categoryId),
                Map.of("categoryId", categoryId)
        );
    }

    /**
     * Create exception for generic resource not found
     *
     * @param resourceType the type of resource
     * @param resourceId the resource identifier
     * @return ResourceNotFoundException for generic resource
     */
    public static ResourceNotFoundException resource(String resourceType, Object resourceId) {
        return new ResourceNotFoundException(
                ErrorCode.RESOURCE_NOT_FOUND,
                String.format("%s not found with ID: %s", resourceType, resourceId),
                Map.of("resourceType", resourceType, "resourceId", resourceId)
        );
    }
}
