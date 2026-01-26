package com.interview.api.scheduler.job;

import com.interview.api.scheduler.dto.ExportResult;
import com.interview.api.scheduler.service.DataExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled job for exporting purchase data to the analytics system.
 *
 * <p>Features:</p>
 * <ul>
 *   <li>Runs every 30 minutes</li>
 *   <li>Uses distributed locking (ShedLock) to prevent concurrent execution</li>
 *   <li>Automatically retries failed exports</li>
 *   <li>Logs execution status and metrics</li>
 * </ul>
 *
 * <p>The job queries for orders created since the last checkpoint and sends
 * them in batches to the analytics system. It handles errors gracefully and
 * records failed orders for later retry.</p>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PurchaseDataExportJob {

    private final DataExportService dataExportService;

    @Value("${app.data-export.enabled:true}")
    private boolean exportEnabled;

    @Value("${app.data-export.retry-failed-on-schedule:true}")
    private boolean retryFailedOnSchedule;

    private static final String JOB_NAME = "purchaseDataExport";

    /**
     * Main scheduled export job.
     * Runs every 30 minutes by default, configurable via app.data-export.cron property.
     *
     * <p>The @SchedulerLock annotation ensures that only one instance of this job
     * runs at a time across all application instances in a cluster.</p>
     *
     * <p>Lock timing:</p>
     * <ul>
     *   <li>lockAtLeastFor: 5 minutes - prevents re-execution even if job completes quickly</li>
     *   <li>lockAtMostFor: 25 minutes - auto-release if job hangs (leaves buffer before next run)</li>
     * </ul>
     */
    @Scheduled(cron = "${app.data-export.cron:0 0/30 * * * ?}")
    @SchedulerLock(
            name = "purchaseDataExport",
            lockAtLeastFor = "5m",
            lockAtMostFor = "25m"
    )
    public void exportPurchaseData() {
        log.info("=== Starting scheduled purchase data export ===");
        long startTime = System.currentTimeMillis();

        if (!exportEnabled) {
            log.info("Purchase data export is disabled. Skipping execution.");
            return;
        }

        try {
            // First, retry any failed exports from previous runs
            if (retryFailedOnSchedule) {
                retryFailedExports();
            }

            // Execute the main export
            ExportResult result = dataExportService.executeScheduledExport();

            logExportResult(result, startTime);

        } catch (Exception e) {
            log.error("Purchase data export job failed unexpectedly: {}", e.getMessage(), e);
            // The job will be retried on the next scheduled execution
            // The checkpoint mechanism ensures we don't lose any data
        }

        log.info("=== Completed scheduled purchase data export ===");
    }

    /**
     * Retry any failed exports from previous runs.
     */
    private void retryFailedExports() {
        log.debug("Checking for failed exports to retry...");

        try {
            ExportResult retryResult = dataExportService.retryFailedExports(JOB_NAME);

            if (retryResult.getTotalExported() > 0) {
                log.info("Retry completed: {} records successfully re-exported",
                        retryResult.getTotalExported());
            }

            if (!retryResult.getFailedOrderIds().isEmpty()) {
                log.warn("Retry still has {} failed records",
                        retryResult.getFailedOrderIds().size());
            }

        } catch (Exception e) {
            log.warn("Failed to retry previous exports: {}", e.getMessage());
            // Continue with main export even if retry fails
        }
    }

    /**
     * Log the export result with relevant metrics.
     */
    private void logExportResult(ExportResult result, long startTime) {
        long duration = System.currentTimeMillis() - startTime;

        if (result.isSuccess()) {
            if (result.getTotalExported() == 0) {
                log.info("No new orders to export. Job completed in {} ms", duration);
            } else {
                log.info("Export successful: {} orders exported in {} batches ({} ms)",
                        result.getTotalExported(),
                        result.getSuccessfulBatches(),
                        duration);
            }
        } else {
            log.warn("Export completed with issues: {} exported, {} failed, {} batches failed",
                    result.getTotalExported(),
                    result.getFailedOrderIds() != null ? result.getFailedOrderIds().size() : 0,
                    result.getFailedBatches());

            if (result.getErrorMessage() != null) {
                log.error("Export error: {}", result.getErrorMessage());
            }
        }
    }
}
