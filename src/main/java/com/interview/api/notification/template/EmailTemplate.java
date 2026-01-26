package com.interview.api.notification.template;

import com.interview.api.notification.dto.EmailMessage;
import com.interview.api.notification.dto.NotificationType;
import com.interview.api.notification.service.EmailService;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Abstract base class for email templates.
 * Implements the Template Method Pattern to ensure consistent email sending flow.
 *
 * <p>Template Method Pattern:
 * - Defines the skeleton of the email sending algorithm in send()
 * - Subclasses implement specific steps (getTemplateName, buildTemplateVariables)
 * - Common functionality is provided by default methods
 *
 * @param <T> The type of data used to generate the email
 */
@Slf4j
public abstract class EmailTemplate<T> implements NotificationTemplate<T> {

    protected static final DateTimeFormatter DATE_FORMATTER = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Template Method: Defines the fixed email sending process.
     * This method is final to prevent subclasses from altering the algorithm structure.
     *
     * @param data Source data for generating the email
     * @param emailService Service used to actually send the email
     */
    public final void send(T data, EmailService emailService) {
        // Step 1: Validate preconditions
        if (!shouldSend(data)) {
            log.debug("Email skipped for template {} - shouldSend returned false", 
                    getTemplateName());
            return;
        }

        // Step 2: Build email components
        String subject = getSubject(data);
        String recipient = getRecipient(data);
        String content = buildContent(data);

        // Step 3: Create email message
        EmailMessage message = EmailMessage.builder()
                .to(recipient)
                .subject(subject)
                .htmlBody(content)
                .category(getCategory())
                .referenceId(getReferenceId(data))
                .priority(getPriority())
                .highPriority(isHighPriority())
                .build();

        // Step 4: Pre-send hook (can be overridden)
        beforeSend(data, message);

        // Step 5: Send the email
        log.info("Sending {} email to {} - Subject: {}", 
                getTemplateName(), recipient, subject);
        emailService.send(message);

        // Step 6: Post-send hook (can be overridden)
        afterSend(data, message);
    }

    @Override
    public final NotificationType getType() {
        return NotificationType.EMAIL;
    }

    /**
     * Get the template name for logging and identification.
     *
     * @return The template name
     */
    protected abstract String getTemplateName();

    /**
     * Build template variables for HTML generation.
     *
     * @param data Source data
     * @return Map of variable names to values
     */
    protected abstract Map<String, Object> buildTemplateVariables(T data);

    /**
     * Get a reference ID for tracking purposes.
     *
     * @param data Source data
     * @return Reference ID (e.g., order ID)
     */
    protected abstract String getReferenceId(T data);

    /**
     * Get the email category for classification.
     * Can be overridden by subclasses.
     *
     * @return The email category
     */
    protected String getCategory() {
        return "ORDER";
    }

    /**
     * Get the email priority (1=highest, 5=lowest).
     * Can be overridden by subclasses.
     *
     * @return The priority level
     */
    protected int getPriority() {
        return 3;
    }

    /**
     * Check if this is a high priority email.
     * Can be overridden by subclasses.
     *
     * @return true if high priority
     */
    protected boolean isHighPriority() {
        return false;
    }

    /**
     * Hook method called before sending the email.
     * Can be overridden to add pre-send logic.
     *
     * @param data Source data
     * @param message The email message about to be sent
     */
    protected void beforeSend(T data, EmailMessage message) {
        // Default implementation does nothing
    }

    /**
     * Hook method called after sending the email.
     * Can be overridden to add post-send logic (e.g., logging, metrics).
     *
     * @param data Source data
     * @param message The email message that was sent
     */
    protected void afterSend(T data, EmailMessage message) {
        log.debug("Successfully sent {} email to {}", 
                getTemplateName(), message.getTo());
    }

    /**
     * Helper method to format dates consistently.
     *
     * @param dateTime The date time to format
     * @return Formatted date string
     */
    protected String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATE_FORMATTER) : "N/A";
    }

    /**
     * Build the common HTML email wrapper with header and footer.
     *
     * @param content The main content to wrap
     * @return Complete HTML email
     */
    protected String wrapInHtmlTemplate(String content) {
        return """
                <!DOCTYPE html>
                <html lang="zh-TW">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <style>
                        body { font-family: 'Segoe UI', Arial, sans-serif; line-height: 1.6; color: #333; margin: 0; padding: 0; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 30px; text-align: center; border-radius: 8px 8px 0 0; }
                        .header h1 { margin: 0; font-size: 24px; }
                        .content { background: #ffffff; padding: 30px; border: 1px solid #e0e0e0; }
                        .footer { background: #f5f5f5; padding: 20px; text-align: center; font-size: 12px; color: #666; border-radius: 0 0 8px 8px; }
                        .button { display: inline-block; padding: 12px 30px; background: #667eea; color: white; text-decoration: none; border-radius: 5px; margin: 10px 0; }
                        .info-box { background: #f8f9fa; padding: 15px; border-radius: 5px; margin: 15px 0; border-left: 4px solid #667eea; }
                        .highlight { color: #667eea; font-weight: bold; }
                        table { width: 100%%; border-collapse: collapse; margin: 15px 0; }
                        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #e0e0e0; }
                        th { background: #f8f9fa; font-weight: 600; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        %s
                        <div class="footer">
                            <p>This is an automated message from Interview API Demo</p>
                            <p>Please do not reply directly to this email</p>
                            <p>&copy; 2024 Interview API Demo. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(content);
    }
}
