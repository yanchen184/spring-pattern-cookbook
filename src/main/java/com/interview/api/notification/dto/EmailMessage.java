package com.interview.api.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for email messages.
 * Contains all information needed to send an email.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailMessage {

    /**
     * Recipient email address
     */
    private String to;

    /**
     * Email subject line
     */
    private String subject;

    /**
     * Plain text body (optional if htmlBody is provided)
     */
    private String textBody;

    /**
     * HTML body for rich email content
     */
    private String htmlBody;

    /**
     * CC recipients (optional)
     */
    private List<String> cc;

    /**
     * BCC recipients (optional)
     */
    private List<String> bcc;

    /**
     * Additional email headers (optional)
     */
    private Map<String, String> headers;

    /**
     * Priority level (1=highest, 5=lowest)
     */
    @Builder.Default
    private int priority = 3;

    /**
     * Whether this is a high-importance email
     */
    @Builder.Default
    private boolean highPriority = false;

    /**
     * Category/type of email for tracking
     */
    private String category;

    /**
     * Reference ID for tracking (e.g., orderId)
     */
    private String referenceId;
}
