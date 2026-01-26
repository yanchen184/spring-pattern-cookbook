package com.interview.api.ratelimit.service;

import com.interview.api.ratelimit.dto.RateLimitInfo;

/**
 * Rate Limit Service Interface
 * Provides rate limiting functionality for API requests
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
public interface RateLimitService {

    /**
     * Check if a request is allowed for the given key
     * This method also records the request if allowed
     *
     * @param key Unique identifier for the rate limit bucket (e.g., user ID, IP address)
     * @return true if the request is allowed, false if rate limit exceeded
     */
    boolean allowRequest(String key);

    /**
     * Check if a request is allowed with custom limit and window settings
     *
     * @param key           Unique identifier for the rate limit bucket
     * @param limit         Maximum number of requests allowed
     * @param windowSeconds Time window in seconds
     * @return true if the request is allowed, false if rate limit exceeded
     */
    boolean allowRequest(String key, int limit, int windowSeconds);

    /**
     * Get the current rate limit information for a given key
     *
     * @param key Unique identifier for the rate limit bucket
     * @return RateLimitInfo containing current usage and limits
     */
    RateLimitInfo getRateLimitInfo(String key);

    /**
     * Get the current rate limit information with custom settings
     *
     * @param key           Unique identifier for the rate limit bucket
     * @param limit         Maximum number of requests allowed
     * @param windowSeconds Time window in seconds
     * @return RateLimitInfo containing current usage and limits
     */
    RateLimitInfo getRateLimitInfo(String key, int limit, int windowSeconds);

    /**
     * Get the number of remaining requests for a given key
     *
     * @param key Unique identifier for the rate limit bucket
     * @return Number of remaining requests in the current window
     */
    long getRemainingRequests(String key);

    /**
     * Get the time in seconds until the rate limit resets
     *
     * @param key Unique identifier for the rate limit bucket
     * @return Seconds until reset
     */
    long getResetTimeSeconds(String key);

    /**
     * Get the Unix timestamp when the rate limit resets
     *
     * @param key Unique identifier for the rate limit bucket
     * @return Unix timestamp of reset time
     */
    long getResetTimestamp(String key);

    /**
     * Check if rate limiting is enabled
     *
     * @return true if rate limiting is enabled
     */
    boolean isEnabled();

    /**
     * Get the default rate limit
     *
     * @return Default rate limit
     */
    int getDefaultLimit();

    /**
     * Get the default window in seconds
     *
     * @return Default window in seconds
     */
    int getDefaultWindowSeconds();

    /**
     * Trigger cleanup of expired rate limit entries
     * This is typically called by a scheduled task
     */
    void cleanup();
}
