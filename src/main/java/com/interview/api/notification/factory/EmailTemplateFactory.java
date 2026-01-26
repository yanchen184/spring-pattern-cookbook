package com.interview.api.notification.factory;

import com.interview.api.notification.event.OrderCancelledEvent;
import com.interview.api.notification.event.OrderCreatedEvent;
import com.interview.api.notification.event.OrderShippedEvent;
import com.interview.api.notification.template.EmailTemplate;
import com.interview.api.notification.template.impl.OrderCancelledEmailTemplate;
import com.interview.api.notification.template.impl.OrderCreatedEmailTemplate;
import com.interview.api.notification.template.impl.OrderShippedEmailTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Factory for creating email templates based on event types.
 * Provides a centralized way to get the appropriate template for any order event.
 * 
 * Factory Pattern: Encapsulates the creation logic and makes it easy to add new templates.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailTemplateFactory {

    private final OrderCreatedEmailTemplate orderCreatedEmailTemplate;
    private final OrderShippedEmailTemplate orderShippedEmailTemplate;
    private final OrderCancelledEmailTemplate orderCancelledEmailTemplate;

    /**
     * Get the OrderCreatedEmailTemplate.
     */
    public OrderCreatedEmailTemplate getOrderCreatedTemplate() {
        return orderCreatedEmailTemplate;
    }

    /**
     * Get the OrderShippedEmailTemplate.
     */
    public OrderShippedEmailTemplate getOrderShippedTemplate() {
        return orderShippedEmailTemplate;
    }

    /**
     * Get the OrderCancelledEmailTemplate.
     */
    public OrderCancelledEmailTemplate getOrderCancelledTemplate() {
        return orderCancelledEmailTemplate;
    }

    /**
     * Get the appropriate email template by event type string.
     *
     * @param eventType The event type string (e.g., "ORDER_CREATED")
     * @return Optional containing the template, or empty if no template exists
     */
    public Optional<EmailTemplate<?>> getTemplateByType(String eventType) {
        return switch (eventType) {
            case OrderCreatedEvent.EVENT_TYPE -> Optional.of(orderCreatedEmailTemplate);
            case OrderShippedEvent.EVENT_TYPE -> Optional.of(orderShippedEmailTemplate);
            case OrderCancelledEvent.EVENT_TYPE -> Optional.of(orderCancelledEmailTemplate);
            default -> {
                log.warn("No email template found for event type: {}", eventType);
                yield Optional.empty();
            }
        };
    }

    /**
     * Check if a template exists for the given event type.
     *
     * @param eventType The event type string
     * @return true if a template exists
     */
    public boolean hasTemplate(String eventType) {
        return getTemplateByType(eventType).isPresent();
    }
}
