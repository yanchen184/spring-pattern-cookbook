package com.interview.api.ratelimit.resolver;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * User Key Resolver
 * Resolves a unique identifier for rate limiting from HTTP requests
 *
 * Resolution Strategy (in order of priority):
 * 1. Authorization header (JWT token or API key)
 * 2. X-User-Id header (custom user identifier)
 * 3. X-API-Key header (API key for external clients)
 * 4. Client IP address (fallback)
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Slf4j
@Component
public class UserKeyResolver {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String API_KEY_HEADER = "X-API-Key";
    private static final String FORWARDED_FOR_HEADER = "X-Forwarded-For";
    private static final String REAL_IP_HEADER = "X-Real-IP";

    private static final String KEY_PREFIX = "rate_limit:";

    /**
     * Resolve the rate limit key from the request
     *
     * @param request HTTP request
     * @return Unique key for rate limiting
     */
    public String resolve(HttpServletRequest request) {
        String key = resolveFromAuthorization(request);

        if (!StringUtils.hasText(key)) {
            key = resolveFromUserId(request);
        }

        if (!StringUtils.hasText(key)) {
            key = resolveFromApiKey(request);
        }

        if (!StringUtils.hasText(key)) {
            key = resolveFromIpAddress(request);
        }

        String finalKey = KEY_PREFIX + key;
        log.debug("Resolved rate limit key: {}", finalKey);
        return finalKey;
    }

    /**
     * Resolve key from Authorization header
     * Supports Bearer token (JWT) and API key formats
     */
    private String resolveFromAuthorization(HttpServletRequest request) {
        String authHeader = request.getHeader(AUTHORIZATION_HEADER);

        if (!StringUtils.hasText(authHeader)) {
            return null;
        }

        // Handle Bearer token (JWT)
        if (authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            // Use a hash of the token for privacy
            // In production, you would decode the JWT and extract the user ID
            return "jwt:" + hashToken(token);
        }

        // Handle Basic auth (extract username)
        if (authHeader.startsWith("Basic ")) {
            // In production, decode and extract username
            return "basic:" + hashToken(authHeader.substring(6));
        }

        // Handle plain API key in Authorization header
        return "auth:" + hashToken(authHeader);
    }

    /**
     * Resolve key from X-User-Id header
     */
    private String resolveFromUserId(HttpServletRequest request) {
        String userId = request.getHeader(USER_ID_HEADER);

        if (StringUtils.hasText(userId)) {
            return "user:" + userId;
        }

        return null;
    }

    /**
     * Resolve key from X-API-Key header
     */
    private String resolveFromApiKey(HttpServletRequest request) {
        String apiKey = request.getHeader(API_KEY_HEADER);

        if (StringUtils.hasText(apiKey)) {
            return "apikey:" + hashToken(apiKey);
        }

        return null;
    }

    /**
     * Resolve key from client IP address
     * Handles proxy forwarding headers
     */
    private String resolveFromIpAddress(HttpServletRequest request) {
        String ip = null;

        // Check X-Forwarded-For header (may contain multiple IPs)
        String forwardedFor = request.getHeader(FORWARDED_FOR_HEADER);
        if (StringUtils.hasText(forwardedFor)) {
            // Get the first IP (original client)
            ip = forwardedFor.split(",")[0].trim();
        }

        // Check X-Real-IP header
        if (!StringUtils.hasText(ip)) {
            ip = request.getHeader(REAL_IP_HEADER);
        }

        // Fallback to remote address
        if (!StringUtils.hasText(ip)) {
            ip = request.getRemoteAddr();
        }

        // Normalize localhost
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }

        return "ip:" + ip;
    }

    /**
     * Create a hash of the token for privacy
     * Uses a simple approach for demonstration
     * In production, use a proper hash function
     */
    private String hashToken(String token) {
        if (token == null || token.isEmpty()) {
            return "unknown";
        }

        // Use last 8 characters of token hash for identification
        int hash = token.hashCode();
        return String.format("%08x", hash);
    }

    /**
     * Resolve key with additional context (e.g., endpoint-specific limiting)
     *
     * @param request  HTTP request
     * @param endpoint Endpoint identifier
     * @return Unique key for rate limiting with endpoint context
     */
    public String resolveWithEndpoint(HttpServletRequest request, String endpoint) {
        String baseKey = resolve(request);
        return baseKey + ":" + endpoint;
    }

    /**
     * Get the key type (for logging/monitoring)
     */
    public String getKeyType(HttpServletRequest request) {
        if (StringUtils.hasText(request.getHeader(AUTHORIZATION_HEADER))) {
            return "AUTHORIZATION";
        }
        if (StringUtils.hasText(request.getHeader(USER_ID_HEADER))) {
            return "USER_ID";
        }
        if (StringUtils.hasText(request.getHeader(API_KEY_HEADER))) {
            return "API_KEY";
        }
        return "IP_ADDRESS";
    }
}
