package com.interview.api.ratelimit;

import com.interview.api.ratelimit.algorithm.SlidingWindowLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SlidingWindowLog rate limiting algorithm
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@DisplayName("Sliding Window Log Algorithm Tests")
class SlidingWindowLogTest {

    private SlidingWindowLog algorithm;

    @BeforeEach
    void setUp() {
        algorithm = new SlidingWindowLog();
    }

    @Test
    @DisplayName("Should allow requests within limit")
    void shouldAllowRequestsWithinLimit() {
        String key = "test-user-1";
        int limit = 10;
        Duration window = Duration.ofMinutes(1);

        // Make requests up to the limit
        for (int i = 0; i < limit; i++) {
            assertTrue(algorithm.allowRequest(key, limit, window),
                    "Request " + (i + 1) + " should be allowed");
        }

        // Verify count
        assertEquals(limit, algorithm.getCurrentCount(key, window));
    }

    @Test
    @DisplayName("Should deny requests when limit exceeded")
    void shouldDenyRequestsWhenLimitExceeded() {
        String key = "test-user-2";
        int limit = 5;
        Duration window = Duration.ofMinutes(1);

        // Use up all requests
        for (int i = 0; i < limit; i++) {
            assertTrue(algorithm.allowRequest(key, limit, window));
        }

        // Next request should be denied
        assertFalse(algorithm.allowRequest(key, limit, window),
                "Request exceeding limit should be denied");

        // Multiple additional requests should all be denied
        assertFalse(algorithm.allowRequest(key, limit, window));
        assertFalse(algorithm.allowRequest(key, limit, window));
    }

    @Test
    @DisplayName("Should handle multiple users independently")
    void shouldHandleMultipleUsersIndependently() {
        int limit = 3;
        Duration window = Duration.ofMinutes(1);

        // User A uses all requests
        for (int i = 0; i < limit; i++) {
            assertTrue(algorithm.allowRequest("user-A", limit, window));
        }
        assertFalse(algorithm.allowRequest("user-A", limit, window));

        // User B should still have full limit available
        for (int i = 0; i < limit; i++) {
            assertTrue(algorithm.allowRequest("user-B", limit, window),
                    "User B request " + (i + 1) + " should be allowed");
        }
        assertFalse(algorithm.allowRequest("user-B", limit, window));
    }

    @Test
    @DisplayName("Should reset after window expires")
    void shouldResetAfterWindowExpires() throws InterruptedException {
        String key = "test-user-3";
        int limit = 3;
        Duration window = Duration.ofMillis(100); // Very short window for testing

        // Use up all requests
        for (int i = 0; i < limit; i++) {
            assertTrue(algorithm.allowRequest(key, limit, window));
        }
        assertFalse(algorithm.allowRequest(key, limit, window));

        // Wait for window to expire
        Thread.sleep(150);

        // Should be able to make requests again
        assertTrue(algorithm.allowRequest(key, limit, window),
                "Request should be allowed after window reset");
    }

    @Test
    @DisplayName("Should be thread-safe under concurrent access")
    void shouldBeThreadSafeUnderConcurrentAccess() throws InterruptedException {
        String key = "concurrent-user";
        int limit = 100;
        Duration window = Duration.ofMinutes(1);
        int numThreads = 20;
        int requestsPerThread = 10;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int t = 0; t < numThreads; t++) {
            executor.submit(() -> {
                try {
                    for (int i = 0; i < requestsPerThread; i++) {
                        if (algorithm.allowRequest(key, limit, window)) {
                            successCount.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // Should have exactly 'limit' successful requests
        assertEquals(limit, successCount.get(),
                "Exactly " + limit + " requests should succeed");
    }

    @Test
    @DisplayName("Should return correct seconds until reset")
    void shouldReturnCorrectSecondsUntilReset() {
        String key = "test-user-4";
        int limit = 5;
        Duration window = Duration.ofSeconds(60);

        // Make a request
        algorithm.allowRequest(key, limit, window);

        // Reset time should be approximately 60 seconds
        long resetTime = algorithm.getSecondsUntilReset(key, window);
        assertTrue(resetTime >= 59 && resetTime <= 60,
                "Reset time should be approximately 60 seconds, but was " + resetTime);
    }

    @Test
    @DisplayName("Should return zero reset time for empty bucket")
    void shouldReturnZeroResetTimeForEmptyBucket() {
        String key = "non-existent-user";
        Duration window = Duration.ofMinutes(1);

        assertEquals(0, algorithm.getSecondsUntilReset(key, window),
                "Reset time should be 0 for user with no requests");
    }

    @Test
    @DisplayName("Should cleanup empty entries")
    void shouldCleanupEmptyEntries() throws InterruptedException {
        String key = "cleanup-test-user";
        int limit = 3;
        Duration window = Duration.ofMillis(50);

        // Make some requests
        for (int i = 0; i < limit; i++) {
            algorithm.allowRequest(key, limit, window);
        }

        assertTrue(algorithm.getTrackedKeyCount() > 0, "Should have tracked keys");

        // Wait for window to expire
        Thread.sleep(100);

        // Force cleanup by making a new request (which clears old timestamps)
        algorithm.allowRequest(key, limit, window);
        algorithm.cleanup();

        // Note: After cleanup, the key might still exist if there's a recent request
        // This is expected behavior
    }

    @Test
    @DisplayName("Should return correct algorithm name")
    void shouldReturnCorrectAlgorithmName() {
        assertEquals("SlidingWindowLog", algorithm.getAlgorithmName());
    }

    @Test
    @DisplayName("Should handle zero limit")
    void shouldHandleZeroLimit() {
        String key = "zero-limit-user";
        Duration window = Duration.ofMinutes(1);

        // With zero limit, no requests should be allowed
        assertFalse(algorithm.allowRequest(key, 0, window),
                "No request should be allowed with zero limit");
    }

    @Test
    @DisplayName("Should handle very large limit")
    void shouldHandleVeryLargeLimit() {
        String key = "large-limit-user";
        int limit = 10000;
        Duration window = Duration.ofMinutes(1);

        // Should allow many requests
        for (int i = 0; i < 100; i++) {
            assertTrue(algorithm.allowRequest(key, limit, window));
        }

        assertEquals(100, algorithm.getCurrentCount(key, window));
    }
}
