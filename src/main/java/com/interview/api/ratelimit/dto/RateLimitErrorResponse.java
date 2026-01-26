package com.interview.api.ratelimit.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Rate Limit Error Response DTO
 * Response body returned when rate limit is exceeded (HTTP 429)
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RateLimitErrorResponse {

    /**
     * Error code for rate limit exceeded
     */
    @JsonProperty("error")
    @Builder.Default
    private String error = "RATE_LIMIT_EXCEEDED";

    /**
     * Human-readable error message
     */
    @JsonProperty("message")
    private String message;

    /**
     * Number of seconds until the client can retry
     */
    @JsonProperty("retry_after")
    private long retryAfter;

    /**
     * Current request count in the time window
     */
    @JsonProperty("current_usage")
    private long currentUsage;

    /**
     * Maximum requests allowed in the time window
     */
    @JsonProperty("limit")
    private int limit;

    /**
     * ISO 8601 formatted timestamp when the rate limit resets
     */
    @JsonProperty("reset_at")
    private String resetAt;

    /**
     * Create a rate limit error response from RateLimitInfo
     *
     * @param info Rate limit information
     * @return RateLimitErrorResponse
     */
    public static RateLimitErrorResponse fromRateLimitInfo(RateLimitInfo info) {
        String resetAtIso = Instant.ofEpochSecond(info.getResetAt())
                .atOffset(ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        String message = String.format(
                "API rate limit exceeded. Limit: %d requests per %d seconds",
                info.getLimit(),
                info.getWindowSeconds()
        );

        return RateLimitErrorResponse.builder()
                .error("RATE_LIMIT_EXCEEDED")
                .message(message)
                .retryAfter(info.getRetryAfterSeconds())
                .currentUsage(info.getCurrentUsage())
                .limit(info.getLimit())
                .resetAt(resetAtIso)
                .build();
    }

    /**
     * Create a rate limit error response with custom message
     */
    public static RateLimitErrorResponse create(int limit, int windowSeconds,
                                                 long currentUsage, long retryAfter, long resetTimestamp) {
        String resetAtIso = Instant.ofEpochSecond(resetTimestamp)
                .atOffset(ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        String windowDescription = windowSeconds >= 3600
                ? (windowSeconds / 3600) + " hour" + (windowSeconds >= 7200 ? "s" : "")
                : windowSeconds + " seconds";

        String message = String.format(
                "API rate limit exceeded. Limit: %d requests per %s",
                limit,
                windowDescription
        );

        return RateLimitErrorResponse.builder()
                .error("RATE_LIMIT_EXCEEDED")
                .message(message)
                .retryAfter(retryAfter)
                .currentUsage(currentUsage)
                .limit(limit)
                .resetAt(resetAtIso)
                .build();
    }
}
