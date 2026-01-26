package com.interview.api.exception.types;

import com.interview.api.exception.base.BaseApiException;
import com.interview.api.exception.code.ErrorCode;

import java.util.Map;

/**
 * Authentication Exception (HTTP 401 Unauthorized)
 * Thrown when authentication fails or is required but not provided.
 *
 * <p>Usage examples:</p>
 * <pre>
 * // Invalid credentials
 * throw AuthenticationException.invalidCredentials();
 *
 * // Token expired
 * throw AuthenticationException.tokenExpired();
 *
 * // Invalid token
 * throw AuthenticationException.invalidToken("Token signature verification failed");
 * </pre>
 */
public class AuthenticationException extends BaseApiException {

    /**
     * Construct with error code
     *
     * @param errorCode the error code
     */
    public AuthenticationException(ErrorCode errorCode) {
        super(errorCode);
    }

    /**
     * Construct with error code and message
     *
     * @param errorCode the error code
     * @param message custom message
     */
    public AuthenticationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    /**
     * Construct with error code and details
     *
     * @param errorCode the error code
     * @param details additional details
     */
    public AuthenticationException(ErrorCode errorCode, Map<String, Object> details) {
        super(errorCode, details);
    }

    /**
     * Construct with error code, message, and details
     *
     * @param errorCode the error code
     * @param message custom message
     * @param details additional details
     */
    public AuthenticationException(ErrorCode errorCode, String message, Map<String, Object> details) {
        super(errorCode, message, details);
    }

    // ==================== Factory Methods ====================

    /**
     * Create exception for invalid credentials
     *
     * @return AuthenticationException for invalid credentials
     */
    public static AuthenticationException invalidCredentials() {
        return new AuthenticationException(ErrorCode.INVALID_CREDENTIALS);
    }

    /**
     * Create exception for invalid credentials with username
     *
     * @param username the username that failed authentication
     * @return AuthenticationException for invalid credentials
     */
    public static AuthenticationException invalidCredentials(String username) {
        return new AuthenticationException(
                ErrorCode.INVALID_CREDENTIALS,
                "Invalid username or password",
                Map.of("username", username)
        );
    }

    /**
     * Create exception for expired token
     *
     * @return AuthenticationException for expired token
     */
    public static AuthenticationException tokenExpired() {
        return new AuthenticationException(ErrorCode.TOKEN_EXPIRED);
    }

    /**
     * Create exception for expired token with expiration time
     *
     * @param expiredAt when the token expired
     * @return AuthenticationException for expired token
     */
    public static AuthenticationException tokenExpired(String expiredAt) {
        return new AuthenticationException(
                ErrorCode.TOKEN_EXPIRED,
                String.format("Token expired at %s", expiredAt),
                Map.of("expiredAt", expiredAt)
        );
    }

    /**
     * Create exception for invalid token
     *
     * @return AuthenticationException for invalid token
     */
    public static AuthenticationException invalidToken() {
        return new AuthenticationException(ErrorCode.TOKEN_INVALID);
    }

    /**
     * Create exception for invalid token with reason
     *
     * @param reason the reason why the token is invalid
     * @return AuthenticationException for invalid token
     */
    public static AuthenticationException invalidToken(String reason) {
        return new AuthenticationException(
                ErrorCode.TOKEN_INVALID,
                String.format("Invalid token: %s", reason),
                Map.of("reason", reason)
        );
    }

    /**
     * Create exception for authentication required
     *
     * @return AuthenticationException for authentication required
     */
    public static AuthenticationException authenticationRequired() {
        return new AuthenticationException(ErrorCode.AUTHENTICATION_REQUIRED);
    }

    /**
     * Create exception for authentication required on specific resource
     *
     * @param resource the resource that requires authentication
     * @return AuthenticationException for authentication required
     */
    public static AuthenticationException authenticationRequired(String resource) {
        return new AuthenticationException(
                ErrorCode.AUTHENTICATION_REQUIRED,
                String.format("Authentication required to access: %s", resource),
                Map.of("resource", resource)
        );
    }
}
