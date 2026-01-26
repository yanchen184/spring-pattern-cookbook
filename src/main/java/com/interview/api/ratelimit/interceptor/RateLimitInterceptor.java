package com.interview.api.ratelimit.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.api.ratelimit.dto.RateLimitErrorResponse;
import com.interview.api.ratelimit.dto.RateLimitInfo;
import com.interview.api.ratelimit.resolver.UserKeyResolver;
import com.interview.api.ratelimit.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;

/**
 * Rate Limit Interceptor
 * Spring MVC Interceptor that enforces rate limiting on all API requests
 *
 * Features:
 * - Global rate limiting for all /api/** endpoints
 * - Standard rate limit headers in all responses
 * - Detailed error response when limit exceeded
 * - Configurable via application properties
 *
 * HTTP Headers:
 * - X-RateLimit-Limit: Maximum requests allowed
 * - X-RateLimit-Remaining: Requests remaining in current window
 * - X-RateLimit-Reset: Unix timestamp when the window resets
 * - Retry-After: Seconds until client can retry (only when exceeded)
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimitService rateLimitService;
    private final UserKeyResolver userKeyResolver;
    private final ObjectMapper objectMapper;

    /**
     * Header names for rate limit information
     */
    private static final String HEADER_LIMIT = "X-RateLimit-Limit";
    private static final String HEADER_REMAINING = "X-RateLimit-Remaining";
    private static final String HEADER_RESET = "X-RateLimit-Reset";
    private static final String HEADER_RETRY_AFTER = "Retry-After";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // Skip rate limiting if disabled
        if (!rateLimitService.isEnabled()) {
            log.trace("Rate limiting is disabled, allowing request");
            return true;
        }

        // Skip OPTIONS requests (CORS preflight)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // Resolve the user key
        String userKey = userKeyResolver.resolve(request);

        // Check if request is allowed
        if (!rateLimitService.allowRequest(userKey)) {
            // Rate limit exceeded
            handleRateLimitExceeded(request, response, userKey);
            return false;
        }

        // Request allowed - add rate limit headers to response
        addRateLimitHeaders(response, userKey);

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                          Object handler, ModelAndView modelAndView) throws Exception {
        // Rate limit headers are already added in preHandle
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) throws Exception {
        // Cleanup if needed
    }

    /**
     * Add rate limit headers to the response
     */
    private void addRateLimitHeaders(HttpServletResponse response, String userKey) {
        RateLimitInfo info = rateLimitService.getRateLimitInfo(userKey);

        response.setHeader(HEADER_LIMIT, String.valueOf(info.getLimit()));
        response.setHeader(HEADER_REMAINING, String.valueOf(info.getRemaining()));
        response.setHeader(HEADER_RESET, String.valueOf(info.getResetAt()));

        log.trace("Added rate limit headers: limit={}, remaining={}, reset={}",
                info.getLimit(), info.getRemaining(), info.getResetAt());
    }

    /**
     * Handle rate limit exceeded scenario
     */
    private void handleRateLimitExceeded(HttpServletRequest request,
                                         HttpServletResponse response,
                                         String userKey) throws IOException {
        RateLimitInfo info = rateLimitService.getRateLimitInfo(userKey);

        // Set rate limit headers
        response.setHeader(HEADER_LIMIT, String.valueOf(info.getLimit()));
        response.setHeader(HEADER_REMAINING, "0");
        response.setHeader(HEADER_RESET, String.valueOf(info.getResetAt()));
        response.setHeader(HEADER_RETRY_AFTER, String.valueOf(info.getRetryAfterSeconds()));

        // Set response status and content type
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // Build error response
        RateLimitErrorResponse errorResponse = RateLimitErrorResponse.fromRateLimitInfo(info);

        // Write JSON response
        String jsonResponse = objectMapper.writeValueAsString(errorResponse);
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();

        log.warn("Rate limit exceeded for key '{}' on path '{}': {}/{} requests",
                userKey, request.getRequestURI(),
                info.getCurrentUsage(), info.getLimit());
    }
}
