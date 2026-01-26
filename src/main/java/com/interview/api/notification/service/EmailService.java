package com.interview.api.notification.service;

import com.interview.api.notification.dto.EmailMessage;

/**
 * Service interface for sending emails.
 * Provides abstraction over the actual email sending mechanism.
 */
public interface EmailService {

    /**
     * Send an email message.
     *
     * @param message The email message to send
     * @throws EmailSendException if the email fails to send
     */
    void send(EmailMessage message);

    /**
     * Send an email message asynchronously.
     *
     * @param message The email message to send
     */
    void sendAsync(EmailMessage message);

    /**
     * Check if the email service is available.
     *
     * @return true if the service is ready to send emails
     */
    boolean isAvailable();
}
