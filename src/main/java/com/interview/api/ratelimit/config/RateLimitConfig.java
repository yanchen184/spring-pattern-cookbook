package com.interview.api.ratelimit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Rate Limit Configuration Properties
 * Binds to application.yml properties under app.rate-limit
 *
 * Configuration example:
 * <pre>
 * app:
 *   rate-limit:
 *     enabled: true
 *     default-limit: 5000
 *     default-window-seconds: 3600
 *     key-prefix: "rate_limit:"
 *     cleanup-interval-seconds: 300
 * </pre>
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "app.rate-limit")
@EnableScheduling
public class RateLimitConfig {

    /**
     * Whether rate limiting is enabled
     * Default: true
     */
    private boolean enabled = true;

    /**
     * Default rate limit (requests per window)
     * Default: 5000
     */
    private int defaultLimit = 5000;

    /**
     * Default time window in seconds
     * Default: 3600 (1 hour)
     */
    private int defaultWindowSeconds = 3600;

    /**
     * Key prefix for rate limit buckets
     * Default: "rate_limit:"
     */
    private String keyPrefix = "rate_limit:";

    /**
     * Cleanup interval in seconds for expired rate limit entries
     * Default: 300 (5 minutes)
     */
    private int cleanupIntervalSeconds = 300;

    /**
     * Algorithm to use for rate limiting
     * Options: "sliding-window-log", "sliding-window-counter"
     * Default: "sliding-window-log"
     */
    private String algorithm = "sliding-window-log";

    /**
     * Whether to include rate limit headers in all responses
     * Default: true
     */
    private boolean includeHeaders = true;

    /**
     * Paths to exclude from rate limiting (comma-separated patterns)
     * Example: "/actuator/**,/health,/info"
     */
    private String excludePaths = "/actuator/**,/health,/info";

    /**
     * Get excluded paths as an array
     */
    public String[] getExcludePathsArray() {
        if (excludePaths == null || excludePaths.isEmpty()) {
            return new String[0];
        }
        return excludePaths.split(",");
    }
}
