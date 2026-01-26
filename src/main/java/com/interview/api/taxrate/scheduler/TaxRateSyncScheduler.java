package com.interview.api.taxrate.scheduler;

import com.interview.api.taxrate.cache.TaxRateCacheService;
import com.interview.api.taxrate.service.TaxRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Scheduler for periodic tax rate synchronization
 * Provides backup mechanism when webhook delivery fails
 * Also handles initial data load on application startup
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaxRateSyncScheduler {

    private final TaxRateService taxRateService;
    private final TaxRateCacheService cacheService;

    @Value("${app.tax-rate.sync.enabled:true}")
    private boolean syncEnabled;

    @Value("${app.tax-rate.sync.initial-load-enabled:true}")
    private boolean initialLoadEnabled;

    @Value("${app.tax-rate.sync.max-consecutive-failures:3}")
    private int maxConsecutiveFailures;

    // Tracks consecutive sync failures for circuit breaker pattern
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private final AtomicBoolean circuitOpen = new AtomicBoolean(false);
    private LocalDateTime lastSuccessfulSync;
    private LocalDateTime lastFailedSync;

    /**
     * Initializes tax rate data on application startup
     * Runs after the application is fully ready
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (!initialLoadEnabled) {
            log.info("Initial tax rate load is disabled");
            return;
        }

        log.info("Application ready - initiating initial tax rate synchronization");
        performSync("INITIAL_LOAD");
    }

    /**
     * Performs periodic full synchronization
     * Default: every hour at minute 0
     * Configurable via app.tax-rate.sync.cron property
     */
    @Scheduled(cron = "${app.tax-rate.sync.cron:0 0 * * * ?}")
    public void scheduledFullSync() {
        if (!syncEnabled) {
            log.debug("Scheduled sync is disabled");
            return;
        }

        if (circuitOpen.get()) {
            log.warn("Circuit breaker is open, skipping scheduled sync");
            return;
        }

        log.info("Starting scheduled tax rate synchronization");
        performSync("SCHEDULED");
    }

    /**
     * Performs health check and validation sync
     * Runs every 15 minutes to validate cache integrity
     */
    @Scheduled(fixedRateString = "${app.tax-rate.sync.validation-interval-ms:900000}")
    public void validationSync() {
        if (!syncEnabled) {
            return;
        }

        log.debug("Running cache validation");

        // Check if external API is available
        if (!taxRateService.isExternalApiAvailable()) {
            log.warn("External tax rate API is unavailable during validation check");
            return;
        }

        // Cleanup expired cache entries
        int cleanedUp = cacheService.cleanupExpired();
        if (cleanedUp > 0) {
            log.info("Cleaned up {} expired cache entries", cleanedUp);
        }

        // Cleanup old event IDs
        cacheService.cleanupEventIds();
    }

    /**
     * Attempts to reset circuit breaker periodically
     * Runs every 5 minutes when circuit is open
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void attemptCircuitBreakerReset() {
        if (!circuitOpen.get()) {
            return;
        }

        log.info("Attempting to reset circuit breaker");

        // Check if external API is available
        if (taxRateService.isExternalApiAvailable()) {
            log.info("External API is available, resetting circuit breaker");
            circuitOpen.set(false);
            consecutiveFailures.set(0);

            // Trigger a sync after circuit reset
            performSync("CIRCUIT_RESET");
        } else {
            log.warn("External API still unavailable, keeping circuit breaker open");
        }
    }

    /**
     * Performs the actual synchronization with error handling
     */
    private void performSync(String triggerSource) {
        log.info("Tax rate sync triggered by: {}", triggerSource);

        try {
            int syncedCount = taxRateService.syncAllTaxRates();

            // Update success tracking
            lastSuccessfulSync = LocalDateTime.now();
            consecutiveFailures.set(0);

            if (circuitOpen.get()) {
                log.info("Sync successful, closing circuit breaker");
                circuitOpen.set(false);
            }

            log.info("Tax rate sync completed successfully: {} rates synchronized", syncedCount);

        } catch (Exception e) {
            lastFailedSync = LocalDateTime.now();
            int failures = consecutiveFailures.incrementAndGet();

            log.error("Tax rate sync failed (attempt {}/{}): {}",
                    failures, maxConsecutiveFailures, e.getMessage());

            // Open circuit breaker if too many failures
            if (failures >= maxConsecutiveFailures && !circuitOpen.get()) {
                log.error("Opening circuit breaker after {} consecutive failures", failures);
                circuitOpen.set(true);
            }
        }
    }

    /**
     * Returns the current sync status for monitoring
     */
    public SyncStatus getSyncStatus() {
        return new SyncStatus(
                syncEnabled,
                circuitOpen.get(),
                consecutiveFailures.get(),
                lastSuccessfulSync,
                lastFailedSync,
                taxRateService.isExternalApiAvailable()
        );
    }

    /**
     * Manually triggers a sync (useful for admin operations)
     */
    public void triggerManualSync() {
        log.info("Manual sync triggered");
        circuitOpen.set(false); // Allow manual sync even if circuit is open
        consecutiveFailures.set(0);
        performSync("MANUAL");
    }

    /**
     * Sync status data class
     */
    public record SyncStatus(
            boolean syncEnabled,
            boolean circuitBreakerOpen,
            int consecutiveFailures,
            LocalDateTime lastSuccessfulSync,
            LocalDateTime lastFailedSync,
            boolean externalApiAvailable
    ) {}
}
