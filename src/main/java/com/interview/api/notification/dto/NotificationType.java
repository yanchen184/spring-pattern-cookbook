package com.interview.api.notification.dto;

/**
 * Enumeration of supported notification types.
 * Used for routing notifications to appropriate channels.
 */
public enum NotificationType {
    EMAIL,
    SMS,
    PUSH,
    IN_APP
}
