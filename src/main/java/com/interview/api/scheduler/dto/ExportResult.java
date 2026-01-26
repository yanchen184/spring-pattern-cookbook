package com.interview.api.scheduler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO representing the result of an export operation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportResult {

    /**
     * Indicates if the export was successful
     */
    private boolean success;

    /**
     * Result message
     */
    private String message;

    /**
     * Total number of records exported
     */
    private int totalExported;

    /**
     * Number of successful batches
     */
    private int successfulBatches;

    /**
     * Number of failed batches
     */
    private int failedBatches;

    /**
     * List of batch IDs that were exported
     */
    @Builder.Default
    private List<String> batchIds = new ArrayList<>();

    /**
     * List of order IDs that failed to export
     */
    @Builder.Default
    private List<Long> failedOrderIds = new ArrayList<>();

    /**
     * Start time of the export operation
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * End time of the export operation
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * Duration of the export in milliseconds
     */
    private long durationMs;

    /**
     * Error message if export failed
     */
    private String errorMessage;

    /**
     * Factory method for successful export
     */
    public static ExportResult success(int totalExported, List<String> batchIds, long durationMs) {
        return ExportResult.builder()
                .success(true)
                .message("Export completed successfully")
                .totalExported(totalExported)
                .successfulBatches(batchIds.size())
                .failedBatches(0)
                .batchIds(batchIds)
                .durationMs(durationMs)
                .build();
    }

    /**
     * Factory method for failed export
     */
    public static ExportResult failure(String errorMessage) {
        return ExportResult.builder()
                .success(false)
                .message("Export failed")
                .errorMessage(errorMessage)
                .totalExported(0)
                .successfulBatches(0)
                .failedBatches(0)
                .build();
    }

    /**
     * Factory method for partial success
     */
    public static ExportResult partialSuccess(int totalExported, int successfulBatches,
                                               int failedBatches, List<Long> failedOrderIds) {
        return ExportResult.builder()
                .success(false)
                .message("Export partially completed")
                .totalExported(totalExported)
                .successfulBatches(successfulBatches)
                .failedBatches(failedBatches)
                .failedOrderIds(failedOrderIds)
                .build();
    }

    /**
     * Factory method for no data to export
     */
    public static ExportResult noData() {
        return ExportResult.builder()
                .success(true)
                .message("No new data to export")
                .totalExported(0)
                .successfulBatches(0)
                .failedBatches(0)
                .build();
    }
}
