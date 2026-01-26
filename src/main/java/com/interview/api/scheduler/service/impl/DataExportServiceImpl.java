package com.interview.api.scheduler.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.api.entity.Order;
import com.interview.api.exception.types.ExternalServiceException;
import com.interview.api.repository.OrderRepository;
import com.interview.api.scheduler.client.AnalyticsApiClient;
import com.interview.api.scheduler.dto.*;
import com.interview.api.scheduler.entity.ExportCheckpoint;
import com.interview.api.scheduler.repository.ExportCheckpointRepository;
import com.interview.api.scheduler.service.DataExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of DataExportService.
 * Handles the actual export logic including batching, checkpointing, and error handling.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DataExportServiceImpl implements DataExportService {

    private final OrderRepository orderRepository;
    private final ExportCheckpointRepository checkpointRepository;
    private final AnalyticsApiClient analyticsApiClient;
    private final ObjectMapper objectMapper;

    private static final String JOB_NAME = "purchaseDataExport";

    @Value("${app.data-export.batch-size:100}")
    private int batchSize;

    @Value("${app.data-export.enabled:true}")
    private boolean exportEnabled;

    @Override
    @Transactional
    public ExportResult executeScheduledExport() {
        log.info("Starting scheduled purchase data export");

        if (!exportEnabled) {
            log.info("Data export is disabled");
            return ExportResult.builder()
                    .success(true)
                    .message("Export is disabled")
                    .build();
        }

        // Get or create checkpoint
        ExportCheckpoint checkpoint = getOrCreateCheckpoint();
        LocalDateTime lastExportTime = checkpoint.getLastExportTime();
        LocalDateTime currentTime = LocalDateTime.now();

        return exportOrdersInRange(lastExportTime, currentTime);
    }

    @Override
    @Transactional
    public ExportResult exportOrdersInRange(LocalDateTime startTime, LocalDateTime endTime) {
        long startMs = System.currentTimeMillis();
        List<String> exportedBatchIds = new ArrayList<>();
        List<Long> failedOrderIds = new ArrayList<>();

        log.info("Exporting orders from {} to {}", startTime, endTime);

        try {
            // Get checkpoint and mark as in progress
            ExportCheckpoint checkpoint = getOrCreateCheckpoint();
            checkpoint.markInProgress();
            checkpointRepository.save(checkpoint);

            // Query new orders
            List<Order> orders = orderRepository.findByCreatedAtBetweenWithDetails(startTime, endTime);

            if (orders.isEmpty()) {
                log.info("No new orders to export");
                checkpoint.setStatus(ExportCheckpoint.ExportStatus.SUCCESS);
                checkpointRepository.save(checkpoint);
                return ExportResult.noData();
            }

            log.info("Found {} orders to export", orders.size());

            // Partition into batches
            List<List<Order>> batches = partition(orders, batchSize);
            int totalBatches = batches.size();
            int successfulBatches = 0;

            for (int i = 0; i < batches.size(); i++) {
                List<Order> batch = batches.get(i);
                try {
                    String batchId = exportBatch(batch, i + 1, totalBatches);
                    exportedBatchIds.add(batchId);
                    successfulBatches++;
                    log.info("Successfully exported batch {}/{} with {} orders",
                            i + 1, totalBatches, batch.size());
                } catch (Exception e) {
                    log.error("Failed to export batch {}/{}: {}",
                            i + 1, totalBatches, e.getMessage());
                    // Collect failed order IDs for retry
                    batch.forEach(order -> failedOrderIds.add(order.getOrderId()));
                }
            }

            // Update checkpoint
            long durationMs = System.currentTimeMillis() - startMs;
            int totalExported = orders.size() - failedOrderIds.size();

            if (failedOrderIds.isEmpty()) {
                // All successful
                checkpoint.markSuccess(
                        exportedBatchIds.isEmpty() ? null : exportedBatchIds.get(exportedBatchIds.size() - 1),
                        totalExported
                );
                checkpoint.setLastExportTime(endTime);
                checkpointRepository.save(checkpoint);

                log.info("Export completed successfully: {} orders in {} ms",
                        totalExported, durationMs);

                return ExportResult.builder()
                        .success(true)
                        .message("Export completed successfully")
                        .totalExported(totalExported)
                        .successfulBatches(successfulBatches)
                        .failedBatches(batches.size() - successfulBatches)
                        .batchIds(exportedBatchIds)
                        .startTime(startTime)
                        .endTime(endTime)
                        .durationMs(durationMs)
                        .build();
            } else {
                // Partial success
                String failedIdsJson = serializeFailedIds(failedOrderIds);
                checkpoint.markPartialSuccess(
                        exportedBatchIds.isEmpty() ? null : exportedBatchIds.get(exportedBatchIds.size() - 1),
                        totalExported,
                        failedIdsJson
                );
                checkpoint.setLastExportTime(endTime);
                checkpointRepository.save(checkpoint);

                log.warn("Export partially completed: {} exported, {} failed",
                        totalExported, failedOrderIds.size());

                return ExportResult.builder()
                        .success(false)
                        .message("Export partially completed")
                        .totalExported(totalExported)
                        .successfulBatches(successfulBatches)
                        .failedBatches(batches.size() - successfulBatches)
                        .batchIds(exportedBatchIds)
                        .failedOrderIds(failedOrderIds)
                        .startTime(startTime)
                        .endTime(endTime)
                        .durationMs(durationMs)
                        .build();
            }

        } catch (Exception e) {
            log.error("Export failed: {}", e.getMessage(), e);

            // Update checkpoint with failure
            ExportCheckpoint checkpoint = getOrCreateCheckpoint();
            checkpoint.markFailed(e.getMessage());
            checkpointRepository.save(checkpoint);

            return ExportResult.failure(e.getMessage());
        }
    }

    @Override
    public String exportBatch(List<Order> orders, int batchSequence, int totalBatches) {
        String batchId = UUID.randomUUID().toString();

        // Convert orders to DTOs
        List<PurchaseOrderDto> orderDtos = orders.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        // Determine data range
        LocalDateTime dataRangeStart = orders.stream()
                .map(Order::getCreatedAt)
                .min(LocalDateTime::compareTo)
                .orElse(LocalDateTime.now());

        LocalDateTime dataRangeEnd = orders.stream()
                .map(Order::getCreatedAt)
                .max(LocalDateTime::compareTo)
                .orElse(LocalDateTime.now());

        // Build batch payload
        PurchaseDataBatch batch = PurchaseDataBatch.builder()
                .batchId(batchId)
                .exportTime(LocalDateTime.now())
                .totalRecords(orders.size())
                .batchSequence(batchSequence)
                .totalBatches(totalBatches)
                .dataRangeStart(dataRangeStart)
                .dataRangeEnd(dataRangeEnd)
                .orders(orderDtos)
                .checksum(calculateChecksum(orderDtos))
                .build();

        // Send to analytics API
        analyticsApiClient.sendPurchaseData(batch);

        return batchId;
    }

    @Override
    public ExportStatusResponse getExportStatus(String jobName) {
        ExportCheckpoint checkpoint = checkpointRepository.findByJobName(jobName)
                .orElse(null);

        ExportStatusResponse response = ExportStatusResponse.fromCheckpoint(checkpoint);

        // Calculate next export time (30 minutes from last export)
        if (checkpoint != null && checkpoint.getLastExportTime() != null) {
            LocalDateTime nextExport = checkpoint.getLastExportTime().plusMinutes(30);
            response.setNextExportTime(nextExport);

            long secondsUntilNext = java.time.Duration.between(
                    LocalDateTime.now(), nextExport).getSeconds();
            response.setNextExportInSeconds(Math.max(0, secondsUntilNext));
        }

        return response;
    }

    @Override
    @Transactional
    public ExportResult retryFailedExports(String jobName) {
        log.info("Retrying failed exports for job: {}", jobName);

        ExportCheckpoint checkpoint = checkpointRepository.findByJobName(jobName)
                .orElse(null);

        if (checkpoint == null || checkpoint.getFailedRecordIds() == null
                || checkpoint.getFailedRecordIds().isEmpty()) {
            log.info("No failed records to retry");
            return ExportResult.builder()
                    .success(true)
                    .message("No failed records to retry")
                    .build();
        }

        try {
            // Parse failed order IDs
            List<Long> failedIds = deserializeFailedIds(checkpoint.getFailedRecordIds());

            if (failedIds.isEmpty()) {
                return ExportResult.builder()
                        .success(true)
                        .message("No failed records to retry")
                        .build();
            }

            // Fetch orders
            List<Order> orders = orderRepository.findByOrderIdInWithDetails(failedIds);

            if (orders.isEmpty()) {
                // Clear failed records if they no longer exist
                checkpoint.setFailedRecordIds(null);
                checkpointRepository.save(checkpoint);
                return ExportResult.builder()
                        .success(true)
                        .message("Failed records no longer exist")
                        .build();
            }

            // Attempt to export
            long startMs = System.currentTimeMillis();
            List<String> exportedBatchIds = new ArrayList<>();
            List<Long> stillFailedIds = new ArrayList<>();

            List<List<Order>> batches = partition(orders, batchSize);
            int totalBatches = batches.size();

            for (int i = 0; i < batches.size(); i++) {
                List<Order> batch = batches.get(i);
                try {
                    String batchId = exportBatch(batch, i + 1, totalBatches);
                    exportedBatchIds.add(batchId);
                } catch (Exception e) {
                    log.error("Retry failed for batch {}: {}", i + 1, e.getMessage());
                    batch.forEach(order -> stillFailedIds.add(order.getOrderId()));
                }
            }

            // Update checkpoint
            if (stillFailedIds.isEmpty()) {
                checkpoint.setFailedRecordIds(null);
                checkpoint.setStatus(ExportCheckpoint.ExportStatus.SUCCESS);
            } else {
                checkpoint.setFailedRecordIds(serializeFailedIds(stillFailedIds));
                checkpoint.setStatus(ExportCheckpoint.ExportStatus.PARTIAL_SUCCESS);
            }
            checkpointRepository.save(checkpoint);

            long durationMs = System.currentTimeMillis() - startMs;
            int totalRetried = orders.size() - stillFailedIds.size();

            return ExportResult.builder()
                    .success(stillFailedIds.isEmpty())
                    .message(stillFailedIds.isEmpty()
                            ? "All failed records retried successfully"
                            : "Some records still failed after retry")
                    .totalExported(totalRetried)
                    .successfulBatches(exportedBatchIds.size())
                    .failedBatches(batches.size() - exportedBatchIds.size())
                    .batchIds(exportedBatchIds)
                    .failedOrderIds(stillFailedIds)
                    .durationMs(durationMs)
                    .build();

        } catch (Exception e) {
            log.error("Retry failed: {}", e.getMessage(), e);
            return ExportResult.failure("Retry failed: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ExportResult triggerManualExport(LocalDateTime startTime, LocalDateTime endTime,
                                            boolean forceExport) {
        log.info("Manual export triggered: startTime={}, endTime={}, force={}",
                startTime, endTime, forceExport);

        if (!exportEnabled && !forceExport) {
            return ExportResult.builder()
                    .success(false)
                    .message("Export is disabled. Use forceExport=true to override.")
                    .build();
        }

        // Use checkpoint time if startTime not provided
        if (startTime == null) {
            ExportCheckpoint checkpoint = getOrCreateCheckpoint();
            startTime = checkpoint.getLastExportTime();
        }

        // Use current time if endTime not provided
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        return exportOrdersInRange(startTime, endTime);
    }

    /**
     * Get or create the export checkpoint for purchase data export.
     */
    private ExportCheckpoint getOrCreateCheckpoint() {
        return checkpointRepository.findByJobName(JOB_NAME)
                .orElseGet(() -> {
                    ExportCheckpoint newCheckpoint = ExportCheckpoint.builder()
                            .jobName(JOB_NAME)
                            .lastExportTime(LocalDateTime.now().minusDays(1)) // Start from 1 day ago
                            .status(ExportCheckpoint.ExportStatus.SUCCESS)
                            .consecutiveFailures(0)
                            .build();
                    return checkpointRepository.save(newCheckpoint);
                });
    }

    /**
     * Convert Order entity to PurchaseOrderDto.
     */
    private PurchaseOrderDto convertToDto(Order order) {
        return PurchaseOrderDto.builder()
                .orderId(order.getOrderId())
                .userId(order.getUser().getUserId())
                .username(order.getUser().getUsername())
                .productId(order.getProduct().getProductId())
                .productName(order.getProduct().getProductName())
                .categoryName(order.getProduct().getProductCategory().getCategoryName())
                .orderAmount(order.getOrderAmount())
                .unitPrice(order.getProduct().getUnitPrice())
                .taxRate(order.getProduct().getTaxRate())
                .totalCost(order.calculateTotalCost())
                .orderStatus(order.getStatus().name())
                .orderTime(order.getCreatedAt())
                .build();
    }

    /**
     * Partition a list into smaller sublists of specified size.
     */
    private <T> List<List<T>> partition(List<T> list, int size) {
        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            partitions.add(list.subList(i, Math.min(i + size, list.size())));
        }
        return partitions;
    }

    /**
     * Serialize list of order IDs to JSON.
     */
    private String serializeFailedIds(List<Long> orderIds) {
        try {
            return objectMapper.writeValueAsString(orderIds);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize order IDs", e);
            return "[]";
        }
    }

    /**
     * Deserialize JSON to list of order IDs.
     */
    private List<Long> deserializeFailedIds(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<Long>>() {});
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize order IDs", e);
            return new ArrayList<>();
        }
    }

    /**
     * Calculate checksum for data integrity verification.
     */
    private String calculateChecksum(List<PurchaseOrderDto> orders) {
        try {
            String data = orders.stream()
                    .map(o -> o.getOrderId() + ":" + o.getTotalCost())
                    .collect(Collectors.joining(","));

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString().substring(0, 16); // Use first 16 chars

        } catch (NoSuchAlgorithmException e) {
            log.warn("Failed to calculate checksum", e);
            return "n/a";
        }
    }
}
