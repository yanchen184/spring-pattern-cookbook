package com.interview.api.scheduler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Request DTO for manually triggering export.
 * Allows specifying custom time range for export.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportTriggerRequest {

    /**
     * Start time for the export range (optional).
     * If not specified, uses the last export time from checkpoint.
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * End time for the export range (optional).
     * If not specified, uses current time.
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * Whether to force export even if no new records exist
     */
    @Builder.Default
    private boolean forceExport = false;

    /**
     * Whether to include failed records from previous exports
     */
    @Builder.Default
    private boolean includeFailedRecords = false;
}
