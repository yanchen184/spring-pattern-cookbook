package com.interview.api.notification.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

/**
 * Additional mail configuration settings.
 * Provides centralized configuration for email-related properties.
 */
@Slf4j
@Configuration
public class MailConfig {

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.port:0}")
    private int mailPort;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${app.notification.email.enabled:true}")
    private boolean emailEnabled;

    @PostConstruct
    public void init() {
        log.info("Mail configuration initialized:");
        log.info("  - Host: {}", mailHost);
        log.info("  - Port: {}", mailPort);
        log.info("  - Username: {}", maskEmail(mailUsername));
        log.info("  - Email enabled: {}", emailEnabled);
        
        if (!emailEnabled) {
            log.warn("Email notifications are DISABLED. Emails will only be logged.");
        }
    }

    private String maskEmail(String email) {
        if (email == null || email.isEmpty()) {
            return "[not configured]";
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 2) {
            return "***" + email.substring(atIndex);
        }
        return email.substring(0, 2) + "***" + email.substring(atIndex);
    }
}
