package com.interview.api.exception.types;

import com.interview.api.exception.base.BaseApiException;
import com.interview.api.exception.code.ErrorCode;

import java.util.Map;

/**
 * Conflict Exception (HTTP 409 Conflict)
 * Thrown when a request conflicts with the current state of the resource.
 *
 * <p>Common scenarios include:</p>
 * <ul>
 *   <li>Duplicate resource creation (e.g., duplicate username)</li>
 *   <li>Optimistic locking failures</li>
 *   <li>Concurrent modification conflicts</li>
 * </ul>
 *
 * <p>Usage examples:</p>
 * <pre>
 * // Duplicate user
 * throw ConflictException.duplicateUser(username, email);
 *
 * // Duplicate order
 * throw ConflictException.duplicateOrder(orderId);
 *
 * // Optimistic lock failure
 * throw ConflictException.optimisticLockFailure("Order", orderId);
 * </pre>
 */
public class ConflictException extends BaseApiException {

    /**
     * Construct with error code
     *
     * @param errorCode the error code
     */
    public ConflictException(ErrorCode errorCode) {
        super(errorCode);
    }

    /**
     * Construct with error code and message
     *
     * @param errorCode the error code
     * @param message custom message
     */
    public ConflictException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    /**
     * Construct with error code and details
     *
     * @param errorCode the error code
     * @param details additional details
     */
    public ConflictException(ErrorCode errorCode, Map<String, Object> details) {
        super(errorCode, details);
    }

    /**
     * Construct with error code, message, and details
     *
     * @param errorCode the error code
     * @param message custom message
     * @param details additional details
     */
    public ConflictException(ErrorCode errorCode, String message, Map<String, Object> details) {
        super(errorCode, message, details);
    }

    // ==================== Factory Methods ====================

    /**
     * Create exception for duplicate resource
     *
     * @param resourceType the type of resource
     * @param identifier the conflicting identifier
     * @return ConflictException for duplicate resource
     */
    public static ConflictException duplicate(String resourceType, Object identifier) {
        return new ConflictException(
                ErrorCode.DUPLICATE_RESOURCE,
                String.format("%s already exists with identifier: %s", resourceType, identifier),
                Map.of(
                        "resourceType", resourceType,
                        "identifier", identifier
                )
        );
    }

    /**
     * Create exception for duplicate user
     *
     * @param username the conflicting username
     * @return ConflictException for duplicate user
     */
    public static ConflictException duplicateUser(String username) {
        return new ConflictException(
                ErrorCode.DUPLICATE_USER,
                String.format("User already exists with username: %s", username),
                Map.of("username", username)
        );
    }

    /**
     * Create exception for duplicate user by email
     *
     * @param email the conflicting email
     * @return ConflictException for duplicate user
     */
    public static ConflictException duplicateUserByEmail(String email) {
        return new ConflictException(
                ErrorCode.DUPLICATE_USER,
                String.format("User already exists with email: %s", email),
                Map.of("email", email)
        );
    }

    /**
     * Create exception for duplicate user with both username and email
     *
     * @param username the conflicting username
     * @param email the conflicting email
     * @return ConflictException for duplicate user
     */
    public static ConflictException duplicateUser(String username, String email) {
        return new ConflictException(
                ErrorCode.DUPLICATE_USER,
                "User already exists with the same username or email",
                Map.of(
                        "username", username,
                        "email", email
                )
        );
    }

    /**
     * Create exception for duplicate order
     *
     * @param orderId the conflicting order ID
     * @return ConflictException for duplicate order
     */
    public static ConflictException duplicateOrder(Long orderId) {
        return new ConflictException(
                ErrorCode.DUPLICATE_ORDER,
                String.format("Duplicate order detected with ID: %d", orderId),
                Map.of("orderId", orderId)
        );
    }

    /**
     * Create exception for optimistic locking failure
     *
     * @param resourceType the type of resource
     * @param resourceId the resource identifier
     * @return ConflictException for optimistic lock failure
     */
    public static ConflictException optimisticLockFailure(String resourceType, Object resourceId) {
        return new ConflictException(
                ErrorCode.OPTIMISTIC_LOCK_FAILURE,
                String.format("%s with ID %s was modified by another request. Please refresh and try again.",
                        resourceType, resourceId),
                Map.of(
                        "resourceType", resourceType,
                        "resourceId", resourceId
                )
        );
    }

    /**
     * Create exception for concurrent modification
     *
     * @param resourceType the type of resource
     * @param resourceId the resource identifier
     * @param expectedVersion the expected version
     * @param actualVersion the actual version found
     * @return ConflictException for concurrent modification
     */
    public static ConflictException concurrentModification(
            String resourceType, Object resourceId, long expectedVersion, long actualVersion) {
        return new ConflictException(
                ErrorCode.OPTIMISTIC_LOCK_FAILURE,
                String.format("%s with ID %s has been modified. Expected version: %d, Actual version: %d",
                        resourceType, resourceId, expectedVersion, actualVersion),
                Map.of(
                        "resourceType", resourceType,
                        "resourceId", resourceId,
                        "expectedVersion", expectedVersion,
                        "actualVersion", actualVersion
                )
        );
    }
}
