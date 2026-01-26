package com.interview.api.ratelimit.dto;

import lombok.Getter;

/**
 * Exception thrown when API rate limit is exceeded
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Getter
public class RateLimitExceededException extends RuntimeException {

    /**
     * Rate limit information at the time of the exception
     */
    private final RateLimitInfo rateLimitInfo;

    /**
     * The key that exceeded the rate limit
     */
    private final String key;

    /**
     * Create a new RateLimitExceededException
     *
     * @param key           The rate limit key
     * @param rateLimitInfo Rate limit information
     */
    public RateLimitExceededException(String key, RateLimitInfo rateLimitInfo) {
        super(String.format("Rate limit exceeded for key '%s'. Limit: %d, Current usage: %d",
                key, rateLimitInfo.getLimit(), rateLimitInfo.getCurrentUsage()));
        this.key = key;
        this.rateLimitInfo = rateLimitInfo;
    }

    /**
     * Create a new RateLimitExceededException with custom message
     *
     * @param message       Custom error message
     * @param key           The rate limit key
     * @param rateLimitInfo Rate limit information
     */
    public RateLimitExceededException(String message, String key, RateLimitInfo rateLimitInfo) {
        super(message);
        this.key = key;
        this.rateLimitInfo = rateLimitInfo;
    }

    /**
     * Get the number of seconds until the client can retry
     *
     * @return Retry after seconds
     */
    public long getRetryAfterSeconds() {
        return rateLimitInfo != null ? rateLimitInfo.getRetryAfterSeconds() : 0;
    }

    /**
     * Get the limit that was exceeded
     *
     * @return The limit
     */
    public int getLimit() {
        return rateLimitInfo != null ? rateLimitInfo.getLimit() : 0;
    }

    /**
     * Get the current usage at the time of exception
     *
     * @return Current usage
     */
    public long getCurrentUsage() {
        return rateLimitInfo != null ? rateLimitInfo.getCurrentUsage() : 0;
    }

    /**
     * Get the reset timestamp
     *
     * @return Reset timestamp in epoch seconds
     */
    public long getResetTimestamp() {
        return rateLimitInfo != null ? rateLimitInfo.getResetAt() : 0;
    }
}
