package com.interview.api.taxrate.cache;

import com.interview.api.taxrate.dto.TaxRateResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Local cache service for tax rates
 * Provides thread-safe caching with automatic expiration
 * Uses ConcurrentHashMap with ReentrantReadWriteLock for optimal read performance
 */
@Slf4j
@Service
public class TaxRateCacheService {

    /**
     * Cache entry wrapper that includes metadata
     */
    private static class CacheEntry {
        private final TaxRateResponse data;
        private final LocalDateTime cachedAt;
        private final LocalDateTime expiresAt;

        CacheEntry(TaxRateResponse data, long ttlSeconds) {
            this.data = data;
            this.cachedAt = LocalDateTime.now();
            this.expiresAt = cachedAt.plusSeconds(ttlSeconds);
        }

        boolean isExpired() {
            return LocalDateTime.now().isAfter(expiresAt);
        }

        TaxRateResponse getData() {
            return data;
        }

        LocalDateTime getCachedAt() {
            return cachedAt;
        }
    }

    private final ConcurrentHashMap<Long, CacheEntry> cache = new ConcurrentHashMap<>();
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Set<String> processedEventIds = Collections.newSetFromMap(new ConcurrentHashMap<>());

    @Value("${app.tax-rate.cache.ttl-seconds:3600}")
    private long cacheTtlSeconds;

    @Value("${app.tax-rate.cache.event-id-retention-minutes:30}")
    private long eventIdRetentionMinutes;

    /**
     * Gets tax rate from cache
     *
     * @param categoryId The category ID to look up
     * @return Optional containing the cached tax rate if present and not expired
     */
    public Optional<TaxRateResponse> get(Long categoryId) {
        rwLock.readLock().lock();
        try {
            CacheEntry entry = cache.get(categoryId);
            if (entry == null) {
                log.debug("Cache miss for category {}", categoryId);
                return Optional.empty();
            }

            if (entry.isExpired()) {
                log.debug("Cache entry expired for category {}", categoryId);
                // Don't remove here - let the caller decide what to do
                return Optional.empty();
            }

            log.debug("Cache hit for category {}, cached at {}", categoryId, entry.getCachedAt());
            return Optional.of(entry.getData());
        } finally {
            rwLock.readLock().unlock();
        }
    }

    /**
     * Gets tax rate value directly from cache
     *
     * @param categoryId The category ID
     * @return Optional containing the BigDecimal tax rate
     */
    public Optional<BigDecimal> getTaxRate(Long categoryId) {
        return get(categoryId).map(TaxRateResponse::getTaxRate);
    }

    /**
     * Puts a tax rate into the cache
     *
     * @param response The tax rate response to cache
     */
    public void put(TaxRateResponse response) {
        if (response == null || response.getCategoryId() == null) {
            log.warn("Attempted to cache null or invalid tax rate response");
            return;
        }

        rwLock.writeLock().lock();
        try {
            CacheEntry entry = new CacheEntry(response, cacheTtlSeconds);
            cache.put(response.getCategoryId(), entry);
            log.info("Cached tax rate for category {}: {}, expires at {}",
                    response.getCategoryId(),
                    response.getTaxRate(),
                    entry.expiresAt);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    /**
     * Puts multiple tax rates into the cache
     *
     * @param responses List of tax rate responses to cache
     */
    public void putAll(List<TaxRateResponse> responses) {
        if (responses == null || responses.isEmpty()) {
            return;
        }

        rwLock.writeLock().lock();
        try {
            for (TaxRateResponse response : responses) {
                if (response != null && response.getCategoryId() != null) {
                    cache.put(response.getCategoryId(), new CacheEntry(response, cacheTtlSeconds));
                }
            }
            log.info("Cached {} tax rates", responses.size());
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    /**
     * Removes a specific entry from the cache
     *
     * @param categoryId The category ID to remove
     */
    public void evict(Long categoryId) {
        rwLock.writeLock().lock();
        try {
            CacheEntry removed = cache.remove(categoryId);
            if (removed != null) {
                log.debug("Evicted cache entry for category {}", categoryId);
            }
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    /**
     * Clears all entries from the cache
     */
    public void clear() {
        rwLock.writeLock().lock();
        try {
            int size = cache.size();
            cache.clear();
            log.info("Cleared {} entries from tax rate cache", size);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    /**
     * Removes expired entries from the cache
     *
     * @return Number of entries removed
     */
    public int cleanupExpired() {
        rwLock.writeLock().lock();
        try {
            int initialSize = cache.size();
            cache.entrySet().removeIf(entry -> entry.getValue().isExpired());
            int removed = initialSize - cache.size();
            if (removed > 0) {
                log.info("Removed {} expired entries from tax rate cache", removed);
            }
            return removed;
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    /**
     * Gets all cached tax rates (non-expired)
     *
     * @return Map of category ID to tax rate response
     */
    public Map<Long, TaxRateResponse> getAll() {
        rwLock.readLock().lock();
        try {
            Map<Long, TaxRateResponse> result = new HashMap<>();
            for (Map.Entry<Long, CacheEntry> entry : cache.entrySet()) {
                if (!entry.getValue().isExpired()) {
                    result.put(entry.getKey(), entry.getValue().getData());
                }
            }
            return result;
        } finally {
            rwLock.readLock().unlock();
        }
    }

    /**
     * Gets cache statistics
     *
     * @return CacheStats object with current cache information
     */
    public CacheStats getStats() {
        rwLock.readLock().lock();
        try {
            int total = cache.size();
            int expired = 0;
            int active = 0;

            for (CacheEntry entry : cache.values()) {
                if (entry.isExpired()) {
                    expired++;
                } else {
                    active++;
                }
            }

            return new CacheStats(total, active, expired, processedEventIds.size());
        } finally {
            rwLock.readLock().unlock();
        }
    }

    /**
     * Checks if an event has already been processed (idempotency check)
     *
     * @param eventId The event ID to check
     * @return true if the event has already been processed
     */
    public boolean isEventProcessed(String eventId) {
        if (eventId == null || eventId.isEmpty()) {
            return false;
        }
        return processedEventIds.contains(eventId);
    }

    /**
     * Marks an event as processed
     *
     * @param eventId The event ID to mark
     */
    public void markEventProcessed(String eventId) {
        if (eventId != null && !eventId.isEmpty()) {
            processedEventIds.add(eventId);
            log.debug("Marked event {} as processed", eventId);
        }
    }

    /**
     * Cleans up old event IDs to prevent memory growth
     * Note: In production, consider using a time-based eviction strategy
     */
    public void cleanupEventIds() {
        if (processedEventIds.size() > 10000) {
            // Simple cleanup - remove half of the entries
            Iterator<String> iterator = processedEventIds.iterator();
            int count = 0;
            while (iterator.hasNext() && count < 5000) {
                iterator.next();
                iterator.remove();
                count++;
            }
            log.info("Cleaned up {} old event IDs", count);
        }
    }

    /**
     * Cache statistics holder
     */
    public record CacheStats(int totalEntries, int activeEntries, int expiredEntries, int processedEvents) {
    }
}
