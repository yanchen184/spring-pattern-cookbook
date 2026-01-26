package com.interview.api.notification.event;

import com.interview.api.entity.Order;

/**
 * Event published when a new order is created.
 * Triggers notifications to inform the user about their order confirmation.
 */
public class OrderCreatedEvent extends OrderEvent {

    public static final String EVENT_TYPE = "ORDER_CREATED";

    public OrderCreatedEvent(Object source, Order order) {
        super(source, order);
    }

    @Override
    public String getEventType() {
        return EVENT_TYPE;
    }
}
