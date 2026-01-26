package com.interview.api.exception.types;

import com.interview.api.exception.base.BaseApiException;
import com.interview.api.exception.code.ErrorCode;

import java.util.Map;

/**
 * Authorization Exception (HTTP 403 Forbidden)
 * Thrown when authenticated user lacks permission to access a resource or perform an action.
 *
 * <p>Usage examples:</p>
 * <pre>
 * // Access denied
 * throw AuthorizationException.accessDenied();
 *
 * // Insufficient permissions
 * throw AuthorizationException.insufficientPermissions("ADMIN", "USER");
 *
 * // Resource access denied
 * throw AuthorizationException.resourceAccessDenied("Order", orderId);
 * </pre>
 */
public class AuthorizationException extends BaseApiException {

    /**
     * Construct with error code
     *
     * @param errorCode the error code
     */
    public AuthorizationException(ErrorCode errorCode) {
        super(errorCode);
    }

    /**
     * Construct with error code and message
     *
     * @param errorCode the error code
     * @param message custom message
     */
    public AuthorizationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    /**
     * Construct with error code and details
     *
     * @param errorCode the error code
     * @param details additional details
     */
    public AuthorizationException(ErrorCode errorCode, Map<String, Object> details) {
        super(errorCode, details);
    }

    /**
     * Construct with error code, message, and details
     *
     * @param errorCode the error code
     * @param message custom message
     * @param details additional details
     */
    public AuthorizationException(ErrorCode errorCode, String message, Map<String, Object> details) {
        super(errorCode, message, details);
    }

    // ==================== Factory Methods ====================

    /**
     * Create exception for access denied
     *
     * @return AuthorizationException for access denied
     */
    public static AuthorizationException accessDenied() {
        return new AuthorizationException(ErrorCode.ACCESS_DENIED);
    }

    /**
     * Create exception for access denied with reason
     *
     * @param reason the reason for denial
     * @return AuthorizationException for access denied
     */
    public static AuthorizationException accessDenied(String reason) {
        return new AuthorizationException(
                ErrorCode.ACCESS_DENIED,
                reason
        );
    }

    /**
     * Create exception for insufficient permissions
     *
     * @param requiredRole the required role
     * @param actualRole the user's actual role
     * @return AuthorizationException for insufficient permissions
     */
    public static AuthorizationException insufficientPermissions(String requiredRole, String actualRole) {
        return new AuthorizationException(
                ErrorCode.INSUFFICIENT_PERMISSIONS,
                String.format("Required role: %s, but user has role: %s", requiredRole, actualRole),
                Map.of(
                        "requiredRole", requiredRole,
                        "actualRole", actualRole
                )
        );
    }

    /**
     * Create exception for insufficient permissions for specific action
     *
     * @param action the action that requires permission
     * @param requiredPermission the required permission
     * @return AuthorizationException for insufficient permissions
     */
    public static AuthorizationException insufficientPermissionsForAction(String action, String requiredPermission) {
        return new AuthorizationException(
                ErrorCode.INSUFFICIENT_PERMISSIONS,
                String.format("Permission '%s' required to perform action: %s", requiredPermission, action),
                Map.of(
                        "action", action,
                        "requiredPermission", requiredPermission
                )
        );
    }

    /**
     * Create exception for resource access denied
     *
     * @param resourceType the type of resource
     * @param resourceId the resource identifier
     * @return AuthorizationException for resource access denied
     */
    public static AuthorizationException resourceAccessDenied(String resourceType, Object resourceId) {
        return new AuthorizationException(
                ErrorCode.RESOURCE_ACCESS_DENIED,
                String.format("Access denied to %s with ID: %s", resourceType, resourceId),
                Map.of(
                        "resourceType", resourceType,
                        "resourceId", resourceId
                )
        );
    }

    /**
     * Create exception for resource access denied for specific user
     *
     * @param resourceType the type of resource
     * @param resourceId the resource identifier
     * @param userId the user ID who was denied
     * @return AuthorizationException for resource access denied
     */
    public static AuthorizationException resourceAccessDenied(
            String resourceType, Object resourceId, Long userId) {
        return new AuthorizationException(
                ErrorCode.RESOURCE_ACCESS_DENIED,
                String.format("User %d does not have access to %s with ID: %s",
                        userId, resourceType, resourceId),
                Map.of(
                        "resourceType", resourceType,
                        "resourceId", resourceId,
                        "userId", userId
                )
        );
    }
}
