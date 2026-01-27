package com.interview.api.scheduler.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;


/**
 * Entity for tracking export checkpoint information.
 * Used to support resume capability and track export progress.
 *
 * <p>This entity stores the last successful export timestamp,
 * allowing the system to resume from where it left off in case
 * of failures or restarts.</p>
 */
@Entity
@Table(name = "export_checkpoints")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExportCheckpoint
{

	/**
	 * Unique job name identifier (e.g., "purchaseDataExport")
	 */
	@Id
	@Column(name = "job_name", length = 100)
	private String jobName;

	/**
	 * Timestamp of the last successful export
	 */
	@Column(name = "last_export_time", nullable = false)
	private LocalDateTime lastExportTime;

	/**
	 * Number of records exported in the last batch
	 */
	@Column(name = "last_export_count")
	private Integer lastExportCount;

	/**
	 * Unique identifier of the last exported batch
	 */
	@Column(name = "last_batch_id", length = 36)
	private String lastBatchId;

	/**
	 * Current status of the export job
	 */
	@Enumerated(EnumType.STRING)
	@Column(name = "status", length = 20, nullable = false)
	@Builder.Default
	private ExportStatus status = ExportStatus.SUCCESS;

	/**
	 * JSON array of order IDs that failed to export
	 * Used for retry mechanism
	 */
	@Column(name = "failed_record_ids", columnDefinition = "TEXT")
	private String failedRecordIds;

	/**
	 * Error message from the last failed export attempt
	 */
	@Column(name = "last_error_message", length = 1000)
	private String lastErrorMessage;

	/**
	 * Number of consecutive failures
	 */
	@Column(name = "consecutive_failures")
	@Builder.Default
	private Integer consecutiveFailures = 0;

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@LastModifiedDate
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	/**
	 * Export status enumeration
	 */
	public enum ExportStatus
	{
		/**
		 * Export completed successfully
		 */
		SUCCESS,
		/**
		 * Export failed
		 */
		FAILED,
		/**
		 * Export is currently in progress
		 */
		IN_PROGRESS,
		/**
		 * Export partially completed with some failures
		 */
		PARTIAL_SUCCESS
	}

	/**
	 * Mark the checkpoint as successfully completed
	 */
	public void markSuccess(String batchId, int exportCount)
	{
		this.status = ExportStatus.SUCCESS;
		this.lastBatchId = batchId;
		this.lastExportCount = exportCount;
		this.lastExportTime = LocalDateTime.now();
		this.consecutiveFailures = 0;
		this.lastErrorMessage = null;
		this.failedRecordIds = null;
	}

	/**
	 * Mark the checkpoint as failed
	 */
	public void markFailed(String errorMessage)
	{
		this.status = ExportStatus.FAILED;
		this.lastErrorMessage = errorMessage;
		this.consecutiveFailures++;
	}

	/**
	 * Mark the checkpoint as in progress
	 */
	public void markInProgress()
	{
		this.status = ExportStatus.IN_PROGRESS;
	}

	/**
	 * Mark the checkpoint as partially successful
	 */
	public void markPartialSuccess(String batchId, int exportCount, String failedIds)
	{
		this.status = ExportStatus.PARTIAL_SUCCESS;
		this.lastBatchId = batchId;
		this.lastExportCount = exportCount;
		this.lastExportTime = LocalDateTime.now();
		this.failedRecordIds = failedIds;
	}
}
