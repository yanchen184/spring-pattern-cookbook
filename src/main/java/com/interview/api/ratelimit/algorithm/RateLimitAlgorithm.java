package com.interview.api.ratelimit.algorithm;

import java.time.Duration;

/**
 * Rate Limit Algorithm Interface
 * Defines the contract for different rate limiting algorithms
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
public interface RateLimitAlgorithm {

    /**
     * Check if a request is allowed based on rate limiting rules
     *
     * @param key    Unique identifier for the rate limit bucket (e.g., user ID, IP address)
     * @param limit  Maximum number of requests allowed within the time window
     * @param window Time window duration
     * @return true if the request is allowed, false if rate limit exceeded
     */
    boolean allowRequest(String key, int limit, Duration window);

    /**
     * Get the current request count for a given key within the time window
     *
     * @param key    Unique identifier for the rate limit bucket
     * @param window Time window duration
     * @return Current number of requests in the window
     */
    long getCurrentCount(String key, Duration window);

    /**
     * Get the time in seconds until the rate limit resets
     *
     * @param key    Unique identifier for the rate limit bucket
     * @param window Time window duration
     * @return Seconds until reset, or 0 if already reset
     */
    long getSecondsUntilReset(String key, Duration window);

    /**
     * Clean up expired entries to prevent memory leaks
     * Should be called periodically for memory-based implementations
     */
    void cleanup();

    /**
     * Get the algorithm name for logging and monitoring purposes
     *
     * @return Algorithm name
     */
    String getAlgorithmName();
}
