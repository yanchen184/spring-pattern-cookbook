package com.interview.api.ratelimit.algorithm;

import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Sliding Window Counter Algorithm Implementation
 *
 * This algorithm divides time into fixed windows and uses weighted counting
 * to approximate a sliding window. It provides a good balance between
 * accuracy and memory efficiency.
 *
 * How it works:
 * 1. Divide time into fixed windows (e.g., 1 hour each)
 * 2. Keep count for current window and previous window
 * 3. Calculate weighted average based on current position in window
 *
 * Example (1 hour window, 5000 limit):
 * - Previous window: 4000 requests
 * - Current window: 500 requests
 * - Position in current window: 25% (15 minutes into hour)
 * - Weighted count = 4000 * 0.75 + 500 = 3500 requests
 *
 * Advantages:
 * - Low memory usage (only stores counts per window)
 * - Fast O(1) operations
 * - Good approximation of sliding window
 *
 * Disadvantages:
 * - Not as precise as SlidingWindowLog
 * - Small approximation error at window boundaries
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Slf4j
public class SlidingWindowCounter implements RateLimitAlgorithm {

    /**
     * Window data containing counts and timestamps
     */
    private static class WindowData {
        final AtomicLong previousCount = new AtomicLong(0);
        final AtomicLong currentCount = new AtomicLong(0);
        volatile long windowStartTime;

        WindowData(long startTime) {
            this.windowStartTime = startTime;
        }
    }

    /**
     * Map of user keys to their window data
     */
    private final ConcurrentHashMap<String, WindowData> windowDataMap;

    public SlidingWindowCounter() {
        this.windowDataMap = new ConcurrentHashMap<>();
    }

    @Override
    public boolean allowRequest(String key, int limit, Duration window) {
        long now = System.currentTimeMillis();
        long windowMillis = window.toMillis();

        WindowData data = windowDataMap.computeIfAbsent(
                key, k -> new WindowData(now)
        );

        synchronized (data) {
            // Check if we need to rotate windows
            rotateWindowsIfNeeded(data, now, windowMillis);

            // Calculate weighted count using sliding window approximation
            double weightedCount = calculateWeightedCount(data, now, windowMillis);

            if (weightedCount < limit) {
                data.currentCount.incrementAndGet();
                log.debug("Rate limit check passed for key '{}': {:.2f}/{} weighted requests",
                        key, weightedCount + 1, limit);
                return true;
            }
        }

        log.debug("Rate limit exceeded for key '{}': weighted count >= {} limit",
                key, limit);
        return false;
    }

    /**
     * Rotate windows if the current window has expired
     */
    private void rotateWindowsIfNeeded(WindowData data, long now, long windowMillis) {
        long windowsSinceStart = (now - data.windowStartTime) / windowMillis;

        if (windowsSinceStart >= 2) {
            // More than 2 windows have passed, reset both
            data.previousCount.set(0);
            data.currentCount.set(0);
            data.windowStartTime = now;
        } else if (windowsSinceStart >= 1) {
            // One window has passed, rotate
            data.previousCount.set(data.currentCount.get());
            data.currentCount.set(0);
            data.windowStartTime = data.windowStartTime + windowMillis;
        }
    }

    /**
     * Calculate the weighted request count using sliding window approximation
     *
     * Formula: previousCount * (1 - positionInCurrentWindow) + currentCount
     */
    private double calculateWeightedCount(WindowData data, long now, long windowMillis) {
        // Calculate position in current window (0.0 to 1.0)
        double positionInWindow = (double) (now - data.windowStartTime) / windowMillis;
        positionInWindow = Math.min(1.0, Math.max(0.0, positionInWindow));

        // Weight from previous window decreases as we move through current window
        double previousWeight = 1.0 - positionInWindow;

        return (data.previousCount.get() * previousWeight) + data.currentCount.get();
    }

    @Override
    public long getCurrentCount(String key, Duration window) {
        WindowData data = windowDataMap.get(key);
        if (data == null) {
            return 0;
        }

        long now = System.currentTimeMillis();
        long windowMillis = window.toMillis();

        synchronized (data) {
            rotateWindowsIfNeeded(data, now, windowMillis);
            return (long) Math.ceil(calculateWeightedCount(data, now, windowMillis));
        }
    }

    @Override
    public long getSecondsUntilReset(String key, Duration window) {
        WindowData data = windowDataMap.get(key);
        if (data == null) {
            return 0;
        }

        long now = System.currentTimeMillis();
        long windowMillis = window.toMillis();

        // Calculate when the current window ends
        long windowEnd = data.windowStartTime + windowMillis;

        if (windowEnd <= now) {
            return 0;
        }

        return (windowEnd - now) / 1000;
    }

    @Override
    public void cleanup() {
        long now = System.currentTimeMillis();
        long cleanupCount = 0;

        for (String key : windowDataMap.keySet()) {
            WindowData data = windowDataMap.get(key);
            if (data != null) {
                synchronized (data) {
                    // Remove entries that have been inactive for more than 2 windows
                    // This is a conservative cleanup to avoid removing active entries
                    if (data.previousCount.get() == 0 && data.currentCount.get() == 0) {
                        windowDataMap.remove(key);
                        cleanupCount++;
                    }
                }
            }
        }

        if (cleanupCount > 0) {
            log.debug("Cleaned up {} inactive rate limit entries", cleanupCount);
        }
    }

    @Override
    public String getAlgorithmName() {
        return "SlidingWindowCounter";
    }

    /**
     * Get the number of tracked keys (for monitoring)
     *
     * @return Number of unique keys being tracked
     */
    public int getTrackedKeyCount() {
        return windowDataMap.size();
    }
}
