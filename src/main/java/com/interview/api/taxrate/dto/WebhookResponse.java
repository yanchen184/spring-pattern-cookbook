package com.interview.api.taxrate.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standard response for webhook endpoints
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WebhookResponse {

    /**
     * Status of the webhook processing
     */
    @JsonProperty("status")
    private WebhookStatus status;

    /**
     * Human-readable message
     */
    @JsonProperty("message")
    private String message;

    /**
     * Event ID for tracking (echoed back from request)
     */
    @JsonProperty("event_id")
    private String eventId;

    /**
     * Timestamp when the webhook was processed
     */
    @JsonProperty("processed_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime processedAt;

    /**
     * Error code if status is FAILED
     */
    @JsonProperty("error_code")
    private String errorCode;

    /**
     * Possible webhook processing statuses
     */
    public enum WebhookStatus {
        ACCEPTED,
        PROCESSED,
        QUEUED,
        REJECTED,
        FAILED
    }

    /**
     * Factory method for successful response
     */
    public static WebhookResponse success(String eventId, String message) {
        return WebhookResponse.builder()
                .status(WebhookStatus.PROCESSED)
                .message(message)
                .eventId(eventId)
                .processedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Factory method for accepted (queued) response
     */
    public static WebhookResponse accepted(String eventId) {
        return WebhookResponse.builder()
                .status(WebhookStatus.ACCEPTED)
                .message("Request accepted and will be processed")
                .eventId(eventId)
                .processedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Factory method for rejected response
     */
    public static WebhookResponse rejected(String eventId, String reason, String errorCode) {
        return WebhookResponse.builder()
                .status(WebhookStatus.REJECTED)
                .message(reason)
                .eventId(eventId)
                .errorCode(errorCode)
                .processedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Factory method for failed response
     */
    public static WebhookResponse failed(String eventId, String reason, String errorCode) {
        return WebhookResponse.builder()
                .status(WebhookStatus.FAILED)
                .message(reason)
                .eventId(eventId)
                .errorCode(errorCode)
                .processedAt(LocalDateTime.now())
                .build();
    }
}
