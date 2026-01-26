package com.interview.api.notification.template.impl;

import com.interview.api.entity.Order;
import com.interview.api.notification.event.OrderShippedEvent;
import com.interview.api.notification.template.EmailTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Email template for order shipment notifications.
 * Sends tracking information when an order is shipped.
 */
@Component
public class OrderShippedEmailTemplate extends EmailTemplate<OrderShippedEvent> {

    private static final String TEMPLATE_NAME = "OrderShippedEmail";

    @Override
    public String getSubject(OrderShippedEvent event) {
        return String.format("[Shipment Update] Your order #%d has been shipped!", 
                event.getOrder().getOrderId());
    }

    @Override
    public String buildContent(OrderShippedEvent event) {
        Map<String, Object> vars = buildTemplateVariables(event);
        
        String trackingSection = "";
        if (event.getTrackingNumber() != null) {
            trackingSection = """
                    <div class="info-box">
                        <strong>Tracking Number:</strong> %s<br>
                        <strong>Carrier:</strong> %s
                    </div>
                    <center>
                        <a href="#" class="button">Track Your Package</a>
                    </center>
                    """.formatted(
                    vars.get("trackingNumber"),
                    vars.get("carrier")
            );
        }
        
        String content = """
                <div class="header">
                    <h1>Your Order Has Shipped!</h1>
                </div>
                <div class="content">
                    <p>Dear <span class="highlight">%s</span>,</p>
                    <p>Great news! Your order has been shipped and is on its way to you.</p>
                    
                    <div class="info-box">
                        <strong>Order Number:</strong> #%d<br>
                        <strong>Shipped Date:</strong> %s
                    </div>
                    
                    <h3>Order Summary</h3>
                    <table>
                        <tr>
                            <th>Product</th>
                            <th>Quantity</th>
                            <th>Total</th>
                        </tr>
                        <tr>
                            <td>%s</td>
                            <td>%d</td>
                            <td>$%s</td>
                        </tr>
                    </table>
                    
                    %s
                    
                    <p>If you have any questions about your delivery, please contact our support team.</p>
                </div>
                """.formatted(
                vars.get("username"),
                vars.get("orderId"),
                vars.get("shippedDate"),
                vars.get("productName"),
                vars.get("quantity"),
                vars.get("totalAmount"),
                trackingSection
        );
        
        return wrapInHtmlTemplate(content);
    }

    @Override
    public String getRecipient(OrderShippedEvent event) {
        return event.getOrder().getUser().getEmail();
    }

    @Override
    protected String getTemplateName() {
        return TEMPLATE_NAME;
    }

    @Override
    protected Map<String, Object> buildTemplateVariables(OrderShippedEvent event) {
        Map<String, Object> vars = new HashMap<>();
        Order order = event.getOrder();
        
        vars.put("orderId", order.getOrderId());
        vars.put("username", order.getUser().getUsername());
        vars.put("shippedDate", formatDateTime(event.getOccurredAt()));
        vars.put("productName", order.getProduct().getProductName());
        vars.put("quantity", order.getOrderAmount());
        vars.put("totalAmount", order.calculateTotalCost());
        vars.put("trackingNumber", event.getTrackingNumber());
        vars.put("carrier", event.getCarrier());
        
        return vars;
    }

    @Override
    protected String getReferenceId(OrderShippedEvent event) {
        return "ORDER-" + event.getOrder().getOrderId();
    }

    @Override
    protected String getCategory() {
        return "ORDER_SHIPMENT";
    }

    @Override
    protected int getPriority() {
        return 2; // Higher priority for shipment notifications
    }
}
