package com.interview.api.notification.template.impl;

import com.interview.api.entity.Order;
import com.interview.api.notification.event.OrderCancelledEvent;
import com.interview.api.notification.template.EmailTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Email template for order cancellation notifications.
 * Sends cancellation confirmation with reason and refund information.
 */
@Component
public class OrderCancelledEmailTemplate extends EmailTemplate<OrderCancelledEvent> {

    private static final String TEMPLATE_NAME = "OrderCancelledEmail";

    @Override
    public String getSubject(OrderCancelledEvent event) {
        return String.format("[Order Cancelled] Your order #%d has been cancelled", 
                event.getOrder().getOrderId());
    }

    @Override
    public String buildContent(OrderCancelledEvent event) {
        Map<String, Object> vars = buildTemplateVariables(event);
        
        String content = """
                <div class="header" style="background: linear-gradient(135deg, #e74c3c 0%%, #c0392b 100%%);">
                    <h1>Order Cancelled</h1>
                </div>
                <div class="content">
                    <p>Dear <span class="highlight">%s</span>,</p>
                    <p>We're writing to confirm that your order has been cancelled as requested.</p>
                    
                    <div class="info-box" style="border-left-color: #e74c3c;">
                        <strong>Order Number:</strong> #%d<br>
                        <strong>Cancellation Date:</strong> %s<br>
                        <strong>Reason:</strong> %s
                    </div>
                    
                    <h3>Cancelled Order Details</h3>
                    <table>
                        <tr>
                            <th>Product</th>
                            <th>Quantity</th>
                            <th>Amount</th>
                        </tr>
                        <tr>
                            <td>%s</td>
                            <td>%d</td>
                            <td>$%s</td>
                        </tr>
                    </table>
                    
                    <div class="info-box">
                        <strong>Refund Information:</strong><br>
                        If you have already been charged, a refund of <strong>$%s</strong> will be processed within 5-7 business days.
                    </div>
                    
                    <p>If you didn't request this cancellation or have any questions, please contact our support team immediately.</p>
                    
                    <center>
                        <a href="#" class="button" style="background: #667eea;">Browse Products</a>
                    </center>
                </div>
                """.formatted(
                vars.get("username"),
                vars.get("orderId"),
                vars.get("cancelledDate"),
                vars.get("cancellationReason"),
                vars.get("productName"),
                vars.get("quantity"),
                vars.get("totalAmount"),
                vars.get("totalAmount")
        );
        
        return wrapInHtmlTemplate(content);
    }

    @Override
    public String getRecipient(OrderCancelledEvent event) {
        return event.getOrder().getUser().getEmail();
    }

    @Override
    protected String getTemplateName() {
        return TEMPLATE_NAME;
    }

    @Override
    protected Map<String, Object> buildTemplateVariables(OrderCancelledEvent event) {
        Map<String, Object> vars = new HashMap<>();
        Order order = event.getOrder();
        
        vars.put("orderId", order.getOrderId());
        vars.put("username", order.getUser().getUsername());
        vars.put("cancelledDate", formatDateTime(event.getOccurredAt()));
        vars.put("cancellationReason", event.getCancellationReason());
        vars.put("productName", order.getProduct().getProductName());
        vars.put("quantity", order.getOrderAmount());
        vars.put("totalAmount", order.calculateTotalCost());
        
        return vars;
    }

    @Override
    protected String getReferenceId(OrderCancelledEvent event) {
        return "ORDER-" + event.getOrder().getOrderId();
    }

    @Override
    protected String getCategory() {
        return "ORDER_CANCELLATION";
    }

    @Override
    protected int getPriority() {
        return 1; // Highest priority for cancellation notifications
    }

    @Override
    protected boolean isHighPriority() {
        return true;
    }
}
