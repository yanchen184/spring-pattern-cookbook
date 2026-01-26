package com.interview.api.notification.template.impl;

import com.interview.api.entity.Order;
import com.interview.api.notification.template.EmailTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Email template for order creation confirmation.
 * Sends a detailed confirmation email when a new order is placed.
 */
@Component
public class OrderCreatedEmailTemplate extends EmailTemplate<Order> {

    private static final String TEMPLATE_NAME = "OrderCreatedEmail";

    @Override
    public String getSubject(Order order) {
        return String.format("[Order Confirmation] Your order #%d has been placed", 
                order.getOrderId());
    }

    @Override
    public String buildContent(Order order) {
        Map<String, Object> vars = buildTemplateVariables(order);
        
        String content = """
                <div class="header">
                    <h1>Order Confirmation</h1>
                </div>
                <div class="content">
                    <p>Dear <span class="highlight">%s</span>,</p>
                    <p>Thank you for your order! We are pleased to confirm that your order has been successfully placed.</p>
                    
                    <div class="info-box">
                        <strong>Order Number:</strong> #%d<br>
                        <strong>Order Date:</strong> %s<br>
                        <strong>Status:</strong> <span class="highlight">%s</span>
                    </div>
                    
                    <h3>Order Details</h3>
                    <table>
                        <tr>
                            <th>Product</th>
                            <th>Category</th>
                            <th>Quantity</th>
                            <th>Unit Price</th>
                        </tr>
                        <tr>
                            <td>%s</td>
                            <td>%s</td>
                            <td>%d</td>
                            <td>$%s</td>
                        </tr>
                    </table>
                    
                    <div class="info-box">
                        <strong>Subtotal:</strong> $%s<br>
                        <strong>Tax Rate:</strong> %s%%<br>
                        <strong style="font-size: 18px;">Total Amount: $%s</strong>
                    </div>
                    
                    <p>We will notify you once your order has been shipped.</p>
                    <p>If you have any questions, please don't hesitate to contact our support team.</p>
                    
                    <center>
                        <a href="#" class="button">Track Your Order</a>
                    </center>
                </div>
                """.formatted(
                vars.get("username"),
                vars.get("orderId"),
                vars.get("orderDate"),
                vars.get("status"),
                vars.get("productName"),
                vars.get("categoryName"),
                vars.get("quantity"),
                vars.get("unitPrice"),
                vars.get("subtotal"),
                vars.get("taxRate"),
                vars.get("totalAmount")
        );
        
        return wrapInHtmlTemplate(content);
    }

    @Override
    public String getRecipient(Order order) {
        return order.getUser().getEmail();
    }

    @Override
    protected String getTemplateName() {
        return TEMPLATE_NAME;
    }

    @Override
    protected Map<String, Object> buildTemplateVariables(Order order) {
        Map<String, Object> vars = new HashMap<>();
        
        vars.put("orderId", order.getOrderId());
        vars.put("username", order.getUser().getUsername());
        vars.put("orderDate", formatDateTime(order.getCreatedAt()));
        vars.put("status", order.getStatus().name());
        vars.put("productName", order.getProduct().getProductName());
        vars.put("categoryName", order.getProduct().getProductCategory().getCategoryName());
        vars.put("quantity", order.getOrderAmount());
        vars.put("unitPrice", order.getProduct().getUnitPrice());
        vars.put("taxRate", order.getProduct().getTaxRate().multiply(BigDecimal.valueOf(100)));
        vars.put("subtotal", order.getProduct().getUnitPrice()
                .multiply(BigDecimal.valueOf(order.getOrderAmount())));
        vars.put("totalAmount", order.calculateTotalCost());
        
        return vars;
    }

    @Override
    protected String getReferenceId(Order order) {
        return "ORDER-" + order.getOrderId();
    }

    @Override
    protected String getCategory() {
        return "ORDER_CONFIRMATION";
    }
}
