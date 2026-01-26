package com.interview.api.scheduler.repository;

import com.interview.api.scheduler.entity.ExportCheckpoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for ExportCheckpoint entity.
 * Provides data access operations for managing export checkpoints.
 */
@Repository
public interface ExportCheckpointRepository extends JpaRepository<ExportCheckpoint, String> {

    /**
     * Find checkpoint by job name
     *
     * @param jobName the job name identifier
     * @return Optional containing the checkpoint if found
     */
    Optional<ExportCheckpoint> findByJobName(String jobName);

    /**
     * Find all checkpoints with failed status
     *
     * @return List of failed checkpoints
     */
    List<ExportCheckpoint> findByStatus(ExportCheckpoint.ExportStatus status);

    /**
     * Find checkpoints that have failed records to retry
     *
     * @return List of checkpoints with failed records
     */
    @Query("SELECT c FROM ExportCheckpoint c WHERE c.failedRecordIds IS NOT NULL AND c.failedRecordIds <> ''")
    List<ExportCheckpoint> findWithFailedRecords();

    /**
     * Update checkpoint status
     *
     * @param jobName the job name identifier
     * @param status the new status
     * @return number of updated records
     */
    @Modifying
    @Query("UPDATE ExportCheckpoint c SET c.status = :status, c.updatedAt = CURRENT_TIMESTAMP WHERE c.jobName = :jobName")
    int updateStatus(@Param("jobName") String jobName, @Param("status") ExportCheckpoint.ExportStatus status);

    /**
     * Update last export time
     *
     * @param jobName the job name identifier
     * @param lastExportTime the new export time
     * @param exportCount the number of exported records
     * @return number of updated records
     */
    @Modifying
    @Query("UPDATE ExportCheckpoint c SET c.lastExportTime = :lastExportTime, c.lastExportCount = :exportCount, " +
           "c.status = 'SUCCESS', c.consecutiveFailures = 0, c.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE c.jobName = :jobName")
    int updateLastExportTime(@Param("jobName") String jobName,
                             @Param("lastExportTime") LocalDateTime lastExportTime,
                             @Param("exportCount") int exportCount);

    /**
     * Find checkpoints that have exceeded the maximum consecutive failures
     *
     * @param maxFailures maximum allowed consecutive failures
     * @return List of checkpoints that need attention
     */
    @Query("SELECT c FROM ExportCheckpoint c WHERE c.consecutiveFailures >= :maxFailures")
    List<ExportCheckpoint> findByConsecutiveFailuresGreaterThanEqual(@Param("maxFailures") int maxFailures);

    /**
     * Reset consecutive failures counter
     *
     * @param jobName the job name identifier
     * @return number of updated records
     */
    @Modifying
    @Query("UPDATE ExportCheckpoint c SET c.consecutiveFailures = 0, c.updatedAt = CURRENT_TIMESTAMP WHERE c.jobName = :jobName")
    int resetConsecutiveFailures(@Param("jobName") String jobName);

    /**
     * Check if a checkpoint exists for the given job name
     *
     * @param jobName the job name identifier
     * @return true if checkpoint exists
     */
    boolean existsByJobName(String jobName);
}
