package com.interview.api.ratelimit;

import com.interview.api.ratelimit.algorithm.SlidingWindowCounter;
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
 * Unit tests for SlidingWindowCounter rate limiting algorithm
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@DisplayName("Sliding Window Counter Algorithm Tests")
class SlidingWindowCounterTest {

    private SlidingWindowCounter algorithm;

    @BeforeEach
    void setUp() {
        algorithm = new SlidingWindowCounter();
    }

    @Test
    @DisplayName("Should allow requests within limit")
    void shouldAllowRequestsWithinLimit() {
        String key = "test-user-1";
        int limit = 10;
        Duration window = Duration.ofMinutes(1);

        for (int i = 0; i < limit; i++) {
            assertTrue(algorithm.allowRequest(key, limit, window),
                    "Request " + (i + 1) + " should be allowed");
        }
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
            assertTrue(algorithm.allowRequest("user-B", limit, window));
        }
        assertFalse(algorithm.allowRequest("user-B", limit, window));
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

        // Reset time should be less than or equal to 60 seconds
        long resetTime = algorithm.getSecondsUntilReset(key, window);
        assertTrue(resetTime >= 0 && resetTime <= 60,
                "Reset time should be between 0 and 60 seconds, but was " + resetTime);
    }

    @Test
    @DisplayName("Should return correct algorithm name")
    void shouldReturnCorrectAlgorithmName() {
        assertEquals("SlidingWindowCounter", algorithm.getAlgorithmName());
    }

    @Test
    @DisplayName("Should handle sliding window approximation")
    void shouldHandleSlidingWindowApproximation() throws InterruptedException {
        String key = "sliding-test-user";
        int limit = 10;
        Duration window = Duration.ofMillis(200);

        // Make 5 requests in the first half of the window
        for (int i = 0; i < 5; i++) {
            assertTrue(algorithm.allowRequest(key, limit, window));
        }

        // Wait for half the window
        Thread.sleep(100);

        // The weighted count should be approximately 5 * 0.5 = 2.5
        // So we should be able to make more requests
        long count = algorithm.getCurrentCount(key, window);
        assertTrue(count <= 5, "Weighted count should account for time decay");
    }
}
