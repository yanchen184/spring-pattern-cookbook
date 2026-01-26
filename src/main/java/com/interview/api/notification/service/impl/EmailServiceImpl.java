package com.interview.api.notification.service.impl;

import com.interview.api.notification.dto.EmailMessage;
import com.interview.api.notification.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Implementation of EmailService using Spring Mail.
 * Handles actual email sending with proper error handling and logging.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@example.com}")
    private String fromAddress;

    @Value("${app.notification.email.enabled:true}")
    private boolean emailEnabled;

    @Override
    public void send(EmailMessage message) {
        if (!emailEnabled) {
            log.info("Email sending is disabled. Would have sent email to: {} with subject: {}",
                    message.getTo(), message.getSubject());
            return;
        }

        try {
            MimeMessage mimeMessage = createMimeMessage(message);
            mailSender.send(mimeMessage);
            log.info("Email sent successfully to: {} [Category: {}, Ref: {}]",
                    message.getTo(), message.getCategory(), message.getReferenceId());
        } catch (MessagingException e) {
            log.error("Failed to create email message for: {} - {}", message.getTo(), e.getMessage());
            throw new EmailSendException("Failed to create email message", e);
        } catch (MailException e) {
            log.error("Failed to send email to: {} - {}", message.getTo(), e.getMessage());
            throw new EmailSendException("Failed to send email", e);
        }
    }

    @Override
    @Async("emailTaskExecutor")
    public void sendAsync(EmailMessage message) {
        send(message);
    }

    @Override
    public boolean isAvailable() {
        return emailEnabled;
    }

    private MimeMessage createMimeMessage(EmailMessage message) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setFrom(fromAddress);
        helper.setTo(message.getTo());
        helper.setSubject(message.getSubject());

        // Set both HTML and plain text if available
        if (message.getHtmlBody() != null && message.getTextBody() != null) {
            helper.setText(message.getTextBody(), message.getHtmlBody());
        } else if (message.getHtmlBody() != null) {
            helper.setText(message.getHtmlBody(), true);
        } else if (message.getTextBody() != null) {
            helper.setText(message.getTextBody(), false);
        }

        // Add CC recipients
        if (message.getCc() != null && !message.getCc().isEmpty()) {
            helper.setCc(message.getCc().toArray(new String[0]));
        }

        // Add BCC recipients
        if (message.getBcc() != null && !message.getBcc().isEmpty()) {
            helper.setBcc(message.getBcc().toArray(new String[0]));
        }

        // Set priority
        if (message.isHighPriority()) {
            helper.setPriority(1);
        } else {
            helper.setPriority(message.getPriority());
        }

        return mimeMessage;
    }

    /**
     * Custom exception for email sending failures.
     */
    public static class EmailSendException extends RuntimeException {
        public EmailSendException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
