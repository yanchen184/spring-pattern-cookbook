package com.interview.api.notification.event;

import com.interview.api.entity.Order;
import lombok.Getter;

/**
 * Event published when an order is shipped.
 * Triggers notifications to inform the user about shipment status.
 */
@Getter
public class OrderShippedEvent extends OrderEvent {

    public static final String EVENT_TYPE = "ORDER_SHIPPED";

    private final String trackingNumber;
    private final String carrier;

    public OrderShippedEvent(Object source, Order order, String trackingNumber, String carrier) {
        super(source, order);
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
    }

    public OrderShippedEvent(Object source, Order order) {
        this(source, order, null, null);
    }

    @Override
    public String getEventType() {
        return EVENT_TYPE;
    }

    @Override
    public String getDescription() {
        String base = super.getDescription();
        if (trackingNumber != null) {
            return base + String.format(" [Tracking: %s via %s]", trackingNumber, carrier);
        }
        return base;
    }
}
