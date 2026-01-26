package com.interview.api.scheduler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.interview.api.scheduler.entity.ExportCheckpoint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for export status response.
 * Provides information about the current state of the export job.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportStatusResponse {

    /**
     * Job name identifier
     */
    private String jobName;

    /**
     * Current status of the export job
     */
    private ExportCheckpoint.ExportStatus status;

    /**
     * Timestamp of the last successful export
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastExportTime;

    /**
     * Number of records in the last export
     */
    private Integer lastExportCount;

    /**
     * ID of the last exported batch
     */
    private String lastBatchId;

    /**
     * Number of consecutive failures
     */
    private Integer consecutiveFailures;

    /**
     * Last error message if any
     */
    private String lastErrorMessage;

    /**
     * Indicates if there are failed records pending retry
     */
    private boolean hasFailedRecords;

    /**
     * Time until next scheduled export (in seconds)
     */
    private Long nextExportInSeconds;

    /**
     * Human-readable next export time
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime nextExportTime;

    /**
     * Factory method to create from ExportCheckpoint entity
     */
    public static ExportStatusResponse fromCheckpoint(ExportCheckpoint checkpoint) {
        if (checkpoint == null) {
            return ExportStatusResponse.builder()
                    .status(ExportCheckpoint.ExportStatus.SUCCESS)
                    .lastExportCount(0)
                    .consecutiveFailures(0)
                    .hasFailedRecords(false)
                    .build();
        }

        return ExportStatusResponse.builder()
                .jobName(checkpoint.getJobName())
                .status(checkpoint.getStatus())
                .lastExportTime(checkpoint.getLastExportTime())
                .lastExportCount(checkpoint.getLastExportCount())
                .lastBatchId(checkpoint.getLastBatchId())
                .consecutiveFailures(checkpoint.getConsecutiveFailures())
                .lastErrorMessage(checkpoint.getLastErrorMessage())
                .hasFailedRecords(checkpoint.getFailedRecordIds() != null
                        && !checkpoint.getFailedRecordIds().isEmpty())
                .build();
    }
}
