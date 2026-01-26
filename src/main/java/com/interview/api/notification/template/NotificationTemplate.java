package com.interview.api.notification.template;

import com.interview.api.notification.dto.NotificationType;

/**
 * Generic interface for notification templates.
 * Defines the contract for building notification content.
 *
 * Strategy Pattern: Different implementations for different notification types.
 *
 * @param <T> The type of data used to generate the notification
 */
public interface NotificationTemplate<T> {

    /**
     * Get the subject line for the notification.
     *
     * @param data Source data for generating the subject
     * @return The notification subject
     */
    String getSubject(T data);

    /**
     * Build the content/body of the notification.
     *
     * @param data Source data for generating the content
     * @return The notification content (text or HTML)
     */
    String buildContent(T data);

    /**
     * Get the recipient identifier for the notification.
     *
     * @param data Source data containing recipient information
     * @return The recipient (email address, phone number, etc.)
     */
    String getRecipient(T data);

    /**
     * Get the type of notification this template produces.
     *
     * @return The notification type
     */
    NotificationType getType();

    /**
     * Check if the notification should be sent based on the data.
     * Can be overridden to add conditional sending logic.
     *
     * @param data Source data for evaluation
     * @return true if notification should be sent
     */
    default boolean shouldSend(T data) {
        return data != null;
    }
}
