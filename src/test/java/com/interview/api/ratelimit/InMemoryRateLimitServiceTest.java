package com.interview.api.ratelimit;

import com.interview.api.ratelimit.algorithm.SlidingWindowLog;
import com.interview.api.ratelimit.dto.RateLimitInfo;
import com.interview.api.ratelimit.service.impl.InMemoryRateLimitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InMemoryRateLimitService
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@DisplayName("InMemoryRateLimitService Tests")
class InMemoryRateLimitServiceTest {

    private InMemoryRateLimitService service;

    @BeforeEach
    void setUp() {
        service = new InMemoryRateLimitService(new SlidingWindowLog());
        service.setEnabled(true);
        service.setDefaultLimit(10);
        service.setDefaultWindowSeconds(60);
    }

    @Test
    @DisplayName("Should allow requests within default limit")
    void shouldAllowRequestsWithinDefaultLimit() {
        String key = "test-user";

        for (int i = 0; i < 10; i++) {
            assertTrue(service.allowRequest(key),
                    "Request " + (i + 1) + " should be allowed");
        }

        assertFalse(service.allowRequest(key),
                "Request exceeding limit should be denied");
    }

    @Test
    @DisplayName("Should allow all requests when disabled")
    void shouldAllowAllRequestsWhenDisabled() {
        service.setEnabled(false);
        String key = "test-user";

        // Should allow unlimited requests when disabled
        for (int i = 0; i < 100; i++) {
            assertTrue(service.allowRequest(key));
        }
    }

    @Test
    @DisplayName("Should return correct rate limit info")
    void shouldReturnCorrectRateLimitInfo() {
        String key = "info-test-user";

        // Make 5 requests
        for (int i = 0; i < 5; i++) {
            service.allowRequest(key);
        }

        RateLimitInfo info = service.getRateLimitInfo(key);

        assertEquals(10, info.getLimit());
        assertEquals(5, info.getCurrentUsage());
        assertEquals(5, info.getRemaining());
        assertEquals(60, info.getWindowSeconds());
        assertFalse(info.isExceeded());
        assertEquals(50.0, info.getUsagePercentage(), 0.01);
    }

    @Test
    @DisplayName("Should return exceeded rate limit info")
    void shouldReturnExceededRateLimitInfo() {
        String key = "exceeded-user";

        // Use up all requests
        for (int i = 0; i < 10; i++) {
            service.allowRequest(key);
        }

        RateLimitInfo info = service.getRateLimitInfo(key);

        assertEquals(10, info.getLimit());
        assertEquals(10, info.getCurrentUsage());
        assertEquals(0, info.getRemaining());
        assertTrue(info.isExceeded());
        assertTrue(info.getRetryAfterSeconds() > 0);
    }

    @Test
    @DisplayName("Should support custom limit and window")
    void shouldSupportCustomLimitAndWindow() {
        String key = "custom-user";
        int customLimit = 5;
        int customWindow = 30;

        for (int i = 0; i < customLimit; i++) {
            assertTrue(service.allowRequest(key, customLimit, customWindow));
        }

        assertFalse(service.allowRequest(key, customLimit, customWindow));

        RateLimitInfo info = service.getRateLimitInfo(key, customLimit, customWindow);
        assertEquals(customLimit, info.getLimit());
        assertEquals(customWindow, info.getWindowSeconds());
    }

    @Test
    @DisplayName("Should return remaining requests correctly")
    void shouldReturnRemainingRequestsCorrectly() {
        String key = "remaining-test";

        assertEquals(10, service.getRemainingRequests(key));

        for (int i = 0; i < 3; i++) {
            service.allowRequest(key);
        }

        assertEquals(7, service.getRemainingRequests(key));
    }

    @Test
    @DisplayName("Should handle null or empty key")
    void shouldHandleNullOrEmptyKey() {
        assertTrue(service.allowRequest(null));
        assertTrue(service.allowRequest(""));
    }

    @Test
    @DisplayName("Should provide correct default values")
    void shouldProvideCorrectDefaultValues() {
        assertTrue(service.isEnabled());
        assertEquals(10, service.getDefaultLimit());
        assertEquals(60, service.getDefaultWindowSeconds());
    }

    @Test
    @DisplayName("Should return reset timestamp")
    void shouldReturnResetTimestamp() {
        String key = "timestamp-test";
        service.allowRequest(key);

        long resetTimestamp = service.getResetTimestamp(key);
        long now = System.currentTimeMillis() / 1000;

        // Reset timestamp should be in the future
        assertTrue(resetTimestamp >= now);
        // But not more than the window duration in the future
        assertTrue(resetTimestamp <= now + 60);
    }
}
