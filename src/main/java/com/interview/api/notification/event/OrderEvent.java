package com.interview.api.notification.event;

import com.interview.api.entity.Order;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

/**
 * Base class for all order-related events.
 * Provides common properties and behavior for order lifecycle events.
 */
@Getter
public abstract class OrderEvent extends ApplicationEvent {

    private final Order order;
    private final LocalDateTime occurredAt;

    protected OrderEvent(Object source, Order order) {
        super(source);
        this.order = order;
        this.occurredAt = LocalDateTime.now();
    }

    /**
     * Get the event type name for logging and routing purposes.
     */
    public abstract String getEventType();

    /**
     * Get a description of the event for logging purposes.
     */
    public String getDescription() {
        return String.format("%s for Order ID: %d at %s",
                getEventType(), order.getOrderId(), occurredAt);
    }
}
