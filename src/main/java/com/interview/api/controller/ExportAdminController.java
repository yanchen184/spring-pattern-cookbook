package com.interview.api.controller;

import com.interview.api.dto.response.ApiResponse;
import com.interview.api.logging.annotation.Loggable;
import com.interview.api.scheduler.dto.ExportResult;
import com.interview.api.scheduler.dto.ExportStatusResponse;
import com.interview.api.scheduler.dto.ExportTriggerRequest;
import com.interview.api.scheduler.service.DataExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * Admin controller for managing data export operations.
 *
 * <p>Provides endpoints to:</p>
 * <ul>
 *   <li>Manually trigger exports</li>
 *   <li>Check export status</li>
 *   <li>Retry failed exports</li>
 * </ul>
 *
 * <p>Note: In production, these endpoints should be secured
 * with admin-level authentication/authorization.</p>
 */
@RestController
@RequestMapping("/api/admin/export")
@RequiredArgsConstructor
@Loggable
public class ExportAdminController
{

	private final DataExportService dataExportService;

	private static final String JOB_NAME = "purchaseDataExport";

	/**
	 * Manually trigger a data export.
	 *
	 * <p>Allows specifying custom time range for export.
	 * If no time range is provided, uses the checkpoint's last export time
	 * as the start and current time as the end.</p>
	 *
	 * @param request optional export trigger parameters
	 * @return export result
	 */
	@PostMapping("/trigger")
	public ResponseEntity<ApiResponse<ExportResult>> triggerExport(
			@RequestBody(required = false) ExportTriggerRequest request)
	{

		if (request == null)
		{
			request = new ExportTriggerRequest();
		}

		ExportResult result = dataExportService.triggerManualExport(
				request.getStartTime(),
				request.getEndTime(),
				request.isForceExport()
		);

		if (result.isSuccess())
		{
			return ResponseEntity.ok(
					ApiResponse.success("Export triggered successfully", result)
			);
		}
		else
		{
			return ResponseEntity.ok(
					ApiResponse.success(result.getMessage(), result)
			);
		}
	}

	/**
	 * Get the current export status.
	 *
	 * @return current export status including last export time and next scheduled time
	 */
	@GetMapping("/status")
	public ResponseEntity<ApiResponse<ExportStatusResponse>> getExportStatus()
	{
		ExportStatusResponse status = dataExportService.getExportStatus(JOB_NAME);

		return ResponseEntity.ok(
				ApiResponse.success("Export status retrieved successfully", status)
		);
	}

	/**
	 * Retry failed exports.
	 *
	 * <p>Attempts to re-export any orders that failed in previous export attempts.
	 * Failed order IDs are stored in the checkpoint and will be retried.</p>
	 *
	 * @return retry result
	 */
	@PostMapping("/retry")
	public ResponseEntity<ApiResponse<ExportResult>> retryFailedExports()
	{
		ExportResult result = dataExportService.retryFailedExports(JOB_NAME);

		if (result.isSuccess())
		{
			return ResponseEntity.ok(
					ApiResponse.success("Retry completed successfully", result)
			);
		}
		else
		{
			return ResponseEntity.ok(
					ApiResponse.success(result.getMessage(), result)
			);
		}
	}

	/**
	 * Get export health status.
	 *
	 * @return health status including consecutive failures and error information
	 */
	@GetMapping("/health")
	public ResponseEntity<ApiResponse<ExportHealthResponse>> getExportHealth()
	{
		ExportStatusResponse status = dataExportService.getExportStatus(JOB_NAME);

		ExportHealthResponse health = ExportHealthResponse.builder()
				.healthy(status.getConsecutiveFailures() == null
						|| status.getConsecutiveFailures() < 3)
				.status(status.getStatus())
				.consecutiveFailures(status.getConsecutiveFailures())
				.hasFailedRecords(status.isHasFailedRecords())
				.lastErrorMessage(status.getLastErrorMessage())
				.build();

		return ResponseEntity.ok(
				ApiResponse.success("Export health retrieved successfully", health)
		);
	}

	/**
	 * Response DTO for export health status.
	 */
	@lombok.Data
	@lombok.Builder
	@lombok.NoArgsConstructor
	@lombok.AllArgsConstructor
	public static class ExportHealthResponse
	{
		private boolean healthy;

		private com.interview.api.scheduler.entity.ExportCheckpoint.ExportStatus status;

		private Integer consecutiveFailures;

		private boolean hasFailedRecords;

		private String lastErrorMessage;
	}
}
