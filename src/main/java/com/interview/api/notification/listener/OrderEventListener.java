package com.interview.api.notification.listener;

import com.interview.api.notification.event.OrderCancelledEvent;
import com.interview.api.notification.event.OrderCreatedEvent;
import com.interview.api.notification.event.OrderShippedEvent;
import com.interview.api.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Event listener for order lifecycle events.
 * Handles order events and triggers appropriate notifications.
 * 
 * Uses @TransactionalEventListener to ensure notifications are only sent
 * after the transaction commits successfully, preventing notification spam
 * for rolled-back transactions.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final NotificationService notificationService;

    /**
     * Handle order created event.
     * Sends confirmation email after transaction commits.
     *
     * @param event The order created event
     */
    @Async("notificationTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent: {}", event.getDescription());
        
        try {
            notificationService.sendOrderCreatedNotification(event.getOrder());
            log.info("Successfully processed OrderCreatedEvent for Order ID: {}", 
                    event.getOrder().getOrderId());
        } catch (Exception e) {
            log.error("Error processing OrderCreatedEvent for Order ID: {} - {}", 
                    event.getOrder().getOrderId(), e.getMessage(), e);
            // Log but don't rethrow - notification failure shouldn't affect the application
        }
    }

    /**
     * Handle order shipped event.
     * Sends shipment notification with tracking info after transaction commits.
     *
     * @param event The order shipped event
     */
    @Async("notificationTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderShipped(OrderShippedEvent event) {
        log.info("Received OrderShippedEvent: {}", event.getDescription());
        
        try {
            notificationService.sendOrderShippedNotification(event);
            log.info("Successfully processed OrderShippedEvent for Order ID: {}", 
                    event.getOrder().getOrderId());
        } catch (Exception e) {
            log.error("Error processing OrderShippedEvent for Order ID: {} - {}", 
                    event.getOrder().getOrderId(), e.getMessage(), e);
        }
    }

    /**
     * Handle order cancelled event.
     * Sends cancellation notification after transaction commits.
     *
     * @param event The order cancelled event
     */
    @Async("notificationTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderCancelled(OrderCancelledEvent event) {
        log.info("Received OrderCancelledEvent: {}", event.getDescription());
        
        try {
            notificationService.sendOrderCancelledNotification(event);
            log.info("Successfully processed OrderCancelledEvent for Order ID: {}", 
                    event.getOrder().getOrderId());
        } catch (Exception e) {
            log.error("Error processing OrderCancelledEvent for Order ID: {} - {}", 
                    event.getOrder().getOrderId(), e.getMessage(), e);
        }
    }

    /**
     * Fallback listener for any order event (for logging/monitoring).
     * Uses regular @EventListener to capture all events including those
     * that might not be in a transactional context.
     *
     * @param event Any order event
     */
    @EventListener
    public void logOrderEvent(com.interview.api.notification.event.OrderEvent event) {
        log.debug("Order event logged: {} at {}", 
                event.getEventType(), event.getOccurredAt());
    }
}
