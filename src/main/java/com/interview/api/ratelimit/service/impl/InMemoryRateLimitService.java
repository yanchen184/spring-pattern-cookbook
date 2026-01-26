package com.interview.api.ratelimit.service.impl;

import com.interview.api.ratelimit.algorithm.RateLimitAlgorithm;
import com.interview.api.ratelimit.algorithm.SlidingWindowLog;
import com.interview.api.ratelimit.dto.RateLimitInfo;
import com.interview.api.ratelimit.service.RateLimitService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * In-Memory Rate Limit Service Implementation
 *
 * This service uses the Sliding Window Log algorithm to provide
 * precise rate limiting for API requests. It stores all data in memory,
 * making it suitable for single-instance deployments.
 *
 * For distributed systems, consider using RedisRateLimitService instead.
 *
 * Features:
 * - Precise sliding window rate limiting
 * - Thread-safe operations
 * - Automatic cleanup of expired entries
 * - Configurable limits and windows
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Slf4j
@Service
public class InMemoryRateLimitService implements RateLimitService {

    private final RateLimitAlgorithm algorithm;

    @Value("${app.rate-limit.enabled:true}")
    private boolean enabled;

    @Value("${app.rate-limit.default-limit:5000}")
    private int defaultLimit;

    @Value("${app.rate-limit.default-window-seconds:3600}")
    private int defaultWindowSeconds;

    public InMemoryRateLimitService() {
        // Using SlidingWindowLog for precise rate limiting
        this.algorithm = new SlidingWindowLog();
    }

    /**
     * Constructor for testing with custom algorithm
     */
    public InMemoryRateLimitService(RateLimitAlgorithm algorithm) {
        this.algorithm = algorithm;
    }

    @PostConstruct
    public void init() {
        log.info("InMemoryRateLimitService initialized with algorithm: {}, " +
                        "enabled: {}, defaultLimit: {}, defaultWindowSeconds: {}",
                algorithm.getAlgorithmName(), enabled, defaultLimit, defaultWindowSeconds);
    }

    @Override
    public boolean allowRequest(String key) {
        return allowRequest(key, defaultLimit, defaultWindowSeconds);
    }

    @Override
    public boolean allowRequest(String key, int limit, int windowSeconds) {
        if (!enabled) {
            return true;
        }

        if (key == null || key.isEmpty()) {
            log.warn("Rate limit check called with null or empty key, allowing request");
            return true;
        }

        Duration window = Duration.ofSeconds(windowSeconds);
        boolean allowed = algorithm.allowRequest(key, limit, window);

        if (!allowed) {
            log.info("Rate limit exceeded for key '{}': limit={}, window={}s",
                    key, limit, windowSeconds);
        }

        return allowed;
    }

    @Override
    public RateLimitInfo getRateLimitInfo(String key) {
        return getRateLimitInfo(key, defaultLimit, defaultWindowSeconds);
    }

    @Override
    public RateLimitInfo getRateLimitInfo(String key, int limit, int windowSeconds) {
        Duration window = Duration.ofSeconds(windowSeconds);

        long currentCount = algorithm.getCurrentCount(key, window);
        long remaining = Math.max(0, limit - currentCount);
        long secondsUntilReset = algorithm.getSecondsUntilReset(key, window);
        long resetTimestamp = Instant.now().getEpochSecond() + secondsUntilReset;

        return RateLimitInfo.builder()
                .key(key)
                .limit(limit)
                .remaining(remaining)
                .currentUsage(currentCount)
                .windowSeconds(windowSeconds)
                .resetAt(resetTimestamp)
                .retryAfterSeconds(remaining == 0 ? secondsUntilReset : 0)
                .build();
    }

    @Override
    public long getRemainingRequests(String key) {
        if (!enabled) {
            return defaultLimit;
        }

        Duration window = Duration.ofSeconds(defaultWindowSeconds);
        long currentCount = algorithm.getCurrentCount(key, window);
        return Math.max(0, defaultLimit - currentCount);
    }

    @Override
    public long getResetTimeSeconds(String key) {
        if (!enabled) {
            return 0;
        }

        Duration window = Duration.ofSeconds(defaultWindowSeconds);
        return algorithm.getSecondsUntilReset(key, window);
    }

    @Override
    public long getResetTimestamp(String key) {
        return Instant.now().getEpochSecond() + getResetTimeSeconds(key);
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public int getDefaultLimit() {
        return defaultLimit;
    }

    @Override
    public int getDefaultWindowSeconds() {
        return defaultWindowSeconds;
    }

    /**
     * Scheduled cleanup task to remove expired entries
     * Runs every 5 minutes
     */
    @Override
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void cleanup() {
        if (enabled) {
            log.debug("Running rate limit cleanup task");
            algorithm.cleanup();
        }
    }

    @PreDestroy
    public void destroy() {
        log.info("InMemoryRateLimitService shutting down");
    }

    /**
     * Set enabled state (for testing or runtime configuration)
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        log.info("Rate limiting {}abled", enabled ? "en" : "dis");
    }

    /**
     * Set default limit (for testing or runtime configuration)
     */
    public void setDefaultLimit(int defaultLimit) {
        this.defaultLimit = defaultLimit;
        log.info("Rate limit default limit set to {}", defaultLimit);
    }

    /**
     * Set default window seconds (for testing or runtime configuration)
     */
    public void setDefaultWindowSeconds(int defaultWindowSeconds) {
        this.defaultWindowSeconds = defaultWindowSeconds;
        log.info("Rate limit default window set to {} seconds", defaultWindowSeconds);
    }
}
