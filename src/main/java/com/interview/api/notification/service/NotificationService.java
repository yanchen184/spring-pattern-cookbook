package com.interview.api.notification.service;

import com.interview.api.entity.Order;
import com.interview.api.notification.event.OrderCancelledEvent;
import com.interview.api.notification.event.OrderShippedEvent;

/**
 * High-level service interface for sending notifications.
 * Coordinates multiple notification channels and templates.
 */
public interface NotificationService {

    /**
     * Send order creation confirmation notification.
     *
     * @param order The newly created order
     */
    void sendOrderCreatedNotification(Order order);

    /**
     * Send order shipped notification with tracking info.
     *
     * @param event The shipment event containing order and tracking details
     */
    void sendOrderShippedNotification(OrderShippedEvent event);

    /**
     * Send order cancellation notification.
     *
     * @param event The cancellation event containing order and reason
     */
    void sendOrderCancelledNotification(OrderCancelledEvent event);
}
