package com.interview.api.scheduler.service;

import com.interview.api.entity.Order;
import com.interview.api.scheduler.dto.ExportResult;
import com.interview.api.scheduler.dto.ExportStatusResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service interface for data export operations.
 * Handles exporting purchase data to the analytics system.
 */
public interface DataExportService {

    /**
     * Export orders within the specified time range.
     *
     * @param startTime start of the time range
     * @param endTime end of the time range
     * @return ExportResult containing the outcome of the export
     */
    ExportResult exportOrdersInRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * Export a batch of orders.
     *
     * @param orders the orders to export
     * @param batchSequence the sequence number of this batch
     * @param totalBatches the total number of batches
     * @return the batch ID if successful
     */
    String exportBatch(List<Order> orders, int batchSequence, int totalBatches);

    /**
     * Get the current export status for a job.
     *
     * @param jobName the job name identifier
     * @return ExportStatusResponse with current status information
     */
    ExportStatusResponse getExportStatus(String jobName);

    /**
     * Retry exporting failed records from previous exports.
     *
     * @param jobName the job name identifier
     * @return ExportResult containing the outcome of the retry
     */
    ExportResult retryFailedExports(String jobName);

    /**
     * Execute the scheduled export for purchase data.
     *
     * @return ExportResult containing the outcome of the export
     */
    ExportResult executeScheduledExport();

    /**
     * Manually trigger an export with optional custom time range.
     *
     * @param startTime optional start time (uses checkpoint if null)
     * @param endTime optional end time (uses current time if null)
     * @param forceExport whether to export even if no new data
     * @return ExportResult containing the outcome of the export
     */
    ExportResult triggerManualExport(LocalDateTime startTime, LocalDateTime endTime, boolean forceExport);
}
