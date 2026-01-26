package com.interview.api.scheduler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO representing a batch of purchase data for export.
 * This is the main payload sent to the analytics system.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseDataBatch {

    /**
     * Unique batch identifier (UUID)
     */
    private String batchId;

    /**
     * Timestamp when this batch was created for export
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime exportTime;

    /**
     * Total number of orders in this batch
     */
    private int totalRecords;

    /**
     * Sequence number within the export session
     * (e.g., batch 1 of 5, batch 2 of 5, etc.)
     */
    private int batchSequence;

    /**
     * Total number of batches in this export session
     */
    private int totalBatches;

    /**
     * Start time of the data range
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dataRangeStart;

    /**
     * End time of the data range
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dataRangeEnd;

    /**
     * Source system identifier
     */
    @Builder.Default
    private String sourceSystem = "interview-api-demo";

    /**
     * API version for compatibility tracking
     */
    @Builder.Default
    private String apiVersion = "1.0.0";

    /**
     * List of purchase orders in this batch
     */
    private List<PurchaseOrderDto> orders;

    /**
     * Checksum for data integrity verification
     */
    private String checksum;
}
