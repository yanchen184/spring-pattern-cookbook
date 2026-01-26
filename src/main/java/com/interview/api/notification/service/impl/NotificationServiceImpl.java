package com.interview.api.notification.service.impl;

import com.interview.api.entity.Order;
import com.interview.api.notification.event.OrderCancelledEvent;
import com.interview.api.notification.event.OrderShippedEvent;
import com.interview.api.notification.service.EmailService;
import com.interview.api.notification.service.NotificationService;
import com.interview.api.notification.template.impl.OrderCancelledEmailTemplate;
import com.interview.api.notification.template.impl.OrderCreatedEmailTemplate;
import com.interview.api.notification.template.impl.OrderShippedEmailTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Implementation of NotificationService.
 * Coordinates the sending of notifications through various channels.
 * 
 * Currently supports email notifications, but can be easily extended
 * to support SMS, push notifications, etc.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final EmailService emailService;
    private final OrderCreatedEmailTemplate orderCreatedEmailTemplate;
    private final OrderShippedEmailTemplate orderShippedEmailTemplate;
    private final OrderCancelledEmailTemplate orderCancelledEmailTemplate;

    @Override
    public void sendOrderCreatedNotification(Order order) {
        log.info("Sending order created notification for Order ID: {}", order.getOrderId());
        
        try {
            orderCreatedEmailTemplate.send(order, emailService);
            log.info("Order created notification sent successfully for Order ID: {}", 
                    order.getOrderId());
        } catch (Exception e) {
            log.error("Failed to send order created notification for Order ID: {} - {}", 
                    order.getOrderId(), e.getMessage(), e);
            // Don't rethrow - notification failure shouldn't affect the main transaction
        }
    }

    @Override
    public void sendOrderShippedNotification(OrderShippedEvent event) {
        log.info("Sending order shipped notification for Order ID: {}", 
                event.getOrder().getOrderId());
        
        try {
            orderShippedEmailTemplate.send(event, emailService);
            log.info("Order shipped notification sent successfully for Order ID: {}", 
                    event.getOrder().getOrderId());
        } catch (Exception e) {
            log.error("Failed to send order shipped notification for Order ID: {} - {}", 
                    event.getOrder().getOrderId(), e.getMessage(), e);
        }
    }

    @Override
    public void sendOrderCancelledNotification(OrderCancelledEvent event) {
        log.info("Sending order cancelled notification for Order ID: {}", 
                event.getOrder().getOrderId());
        
        try {
            orderCancelledEmailTemplate.send(event, emailService);
            log.info("Order cancelled notification sent successfully for Order ID: {}", 
                    event.getOrder().getOrderId());
        } catch (Exception e) {
            log.error("Failed to send order cancelled notification for Order ID: {} - {}", 
                    event.getOrder().getOrderId(), e.getMessage(), e);
        }
    }
}
