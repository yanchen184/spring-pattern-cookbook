package com.interview.api.ratelimit.algorithm;

import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Sliding Window Log Algorithm Implementation
 *
 * This algorithm maintains a log of all request timestamps within the sliding window.
 * It provides precise rate limiting but may consume more memory for high-traffic scenarios.
 *
 * Advantages:
 * - Most accurate rate limiting
 * - Smooth rate limiting without burst allowance at window boundaries
 *
 * Disadvantages:
 * - Higher memory usage (stores all timestamps)
 * - Slightly higher computational cost for cleanup
 *
 * Time Complexity: O(n) for cleanup, O(1) for add
 * Space Complexity: O(n) where n is the number of requests in the window
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Slf4j
public class SlidingWindowLog implements RateLimitAlgorithm {

    /**
     * Request entry containing timestamp and unique sequence number
     */
    private static class RequestEntry implements Comparable<RequestEntry> {
        final long timestamp;
        final long sequence;

        RequestEntry(long timestamp, long sequence) {
            this.timestamp = timestamp;
            this.sequence = sequence;
        }

        @Override
        public int compareTo(RequestEntry other) {
            int cmp = Long.compare(this.timestamp, other.timestamp);
            if (cmp != 0) return cmp;
            return Long.compare(this.sequence, other.sequence);
        }
    }

    /**
     * Bucket containing request entries for a specific key
     */
    private static class RequestBucket {
        private final CopyOnWriteArrayList<RequestEntry> entries = new CopyOnWriteArrayList<>();
        private final AtomicLong sequenceCounter = new AtomicLong(0);
        private final Object lock = new Object();

        boolean addIfAllowed(long timestamp, int limit, long windowStart) {
            synchronized (lock) {
                // Remove expired entries
                entries.removeIf(entry -> entry.timestamp < windowStart);

                // Check limit
                if (entries.size() >= limit) {
                    return false;
                }

                // Add new entry
                entries.add(new RequestEntry(timestamp, sequenceCounter.incrementAndGet()));
                return true;
            }
        }

        int getCount(long windowStart) {
            synchronized (lock) {
                entries.removeIf(entry -> entry.timestamp < windowStart);
                return entries.size();
            }
        }

        long getOldestTimestamp() {
            synchronized (lock) {
                if (entries.isEmpty()) {
                    return 0;
                }
                return entries.stream()
                        .mapToLong(e -> e.timestamp)
                        .min()
                        .orElse(0);
            }
        }

        boolean isEmpty() {
            return entries.isEmpty();
        }
    }

    /**
     * Map of user keys to their request buckets
     */
    private final ConcurrentHashMap<String, RequestBucket> requestBuckets;

    public SlidingWindowLog() {
        this.requestBuckets = new ConcurrentHashMap<>();
    }

    @Override
    public boolean allowRequest(String key, int limit, Duration window) {
        long now = System.currentTimeMillis();
        long windowStart = now - window.toMillis();

        RequestBucket bucket = requestBuckets.computeIfAbsent(key, k -> new RequestBucket());

        boolean allowed = bucket.addIfAllowed(now, limit, windowStart);

        if (allowed) {
            log.debug("Rate limit check passed for key '{}': {}/{} requests in window",
                    key, bucket.getCount(windowStart), limit);
        } else {
            log.debug("Rate limit exceeded for key '{}': {}/{} requests in window",
                    key, bucket.getCount(windowStart), limit);
        }

        return allowed;
    }

    @Override
    public long getCurrentCount(String key, Duration window) {
        RequestBucket bucket = requestBuckets.get(key);
        if (bucket == null) {
            return 0;
        }

        long windowStart = System.currentTimeMillis() - window.toMillis();
        return bucket.getCount(windowStart);
    }

    @Override
    public long getSecondsUntilReset(String key, Duration window) {
        RequestBucket bucket = requestBuckets.get(key);
        if (bucket == null || bucket.isEmpty()) {
            return 0;
        }

        long oldestTimestamp = bucket.getOldestTimestamp();
        if (oldestTimestamp == 0) {
            return 0;
        }

        // Calculate when the oldest request will expire
        long resetTime = oldestTimestamp + window.toMillis();
        long now = System.currentTimeMillis();

        if (resetTime <= now) {
            return 0;
        }

        return (resetTime - now) / 1000;
    }

    @Override
    public void cleanup() {
        long cleanupCount = 0;

        for (String key : requestBuckets.keySet()) {
            RequestBucket bucket = requestBuckets.get(key);
            if (bucket != null && bucket.isEmpty()) {
                requestBuckets.remove(key);
                cleanupCount++;
            }
        }

        if (cleanupCount > 0) {
            log.debug("Cleaned up {} empty rate limit entries", cleanupCount);
        }
    }

    @Override
    public String getAlgorithmName() {
        return "SlidingWindowLog";
    }

    /**
     * Get the number of tracked keys (for monitoring)
     *
     * @return Number of unique keys being tracked
     */
    public int getTrackedKeyCount() {
        return requestBuckets.size();
    }

    /**
     * Get total memory usage estimate in bytes
     *
     * @return Estimated memory usage
     */
    public long getEstimatedMemoryUsage() {
        long totalEntries = 0;
        for (RequestBucket bucket : requestBuckets.values()) {
            totalEntries += bucket.getCount(0);
        }
        // Rough estimate: 16 bytes per entry + overhead
        return totalEntries * 32;
    }
}
