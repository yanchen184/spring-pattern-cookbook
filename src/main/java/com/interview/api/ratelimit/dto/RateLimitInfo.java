package com.interview.api.ratelimit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Rate Limit Information DTO
 * Contains detailed information about current rate limit status
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RateLimitInfo {

    /**
     * The unique identifier for this rate limit bucket
     */
    @JsonProperty("key")
    private String key;

    /**
     * Maximum number of requests allowed in the time window
     */
    @JsonProperty("limit")
    private int limit;

    /**
     * Number of remaining requests allowed
     */
    @JsonProperty("remaining")
    private long remaining;

    /**
     * Current number of requests made in the time window
     */
    @JsonProperty("current_usage")
    private long currentUsage;

    /**
     * Time window duration in seconds
     */
    @JsonProperty("window_seconds")
    private int windowSeconds;

    /**
     * Unix timestamp when the rate limit resets
     */
    @JsonProperty("reset_at")
    private long resetAt;

    /**
     * Number of seconds until the client can retry (0 if not exceeded)
     */
    @JsonProperty("retry_after_seconds")
    private long retryAfterSeconds;

    /**
     * Get the reset time as an ISO 8601 formatted string
     *
     * @return ISO 8601 formatted reset time
     */
    @JsonProperty("reset_at_iso")
    public String getResetAtIso() {
        return Instant.ofEpochSecond(resetAt)
                .atOffset(ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    /**
     * Check if the rate limit has been exceeded
     *
     * @return true if limit exceeded
     */
    public boolean isExceeded() {
        return remaining <= 0;
    }

    /**
     * Get usage percentage
     *
     * @return Usage percentage (0-100)
     */
    @JsonProperty("usage_percentage")
    public double getUsagePercentage() {
        if (limit == 0) {
            return 0;
        }
        return (double) currentUsage / limit * 100;
    }

    /**
     * Create rate limit info for exceeded state
     */
    public static RateLimitInfo exceeded(String key, int limit, int windowSeconds, long resetAt) {
        return RateLimitInfo.builder()
                .key(key)
                .limit(limit)
                .remaining(0)
                .currentUsage(limit)
                .windowSeconds(windowSeconds)
                .resetAt(resetAt)
                .retryAfterSeconds(resetAt - Instant.now().getEpochSecond())
                .build();
    }
}
