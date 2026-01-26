package com.interview.api.notification.event;

import com.interview.api.entity.Order;
import lombok.Getter;

/**
 * Event published when an order is cancelled.
 * Triggers notifications to inform the user about the cancellation.
 */
@Getter
public class OrderCancelledEvent extends OrderEvent {

    public static final String EVENT_TYPE = "ORDER_CANCELLED";

    private final String cancellationReason;

    public OrderCancelledEvent(Object source, Order order, String cancellationReason) {
        super(source, order);
        this.cancellationReason = cancellationReason;
    }

    public OrderCancelledEvent(Object source, Order order) {
        this(source, order, "Customer requested cancellation");
    }

    @Override
    public String getEventType() {
        return EVENT_TYPE;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + String.format(" [Reason: %s]", cancellationReason);
    }
}
