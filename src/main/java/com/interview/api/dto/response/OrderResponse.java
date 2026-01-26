package com.interview.api.dto.response;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.entity.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for Order entity.
 * Includes pricing information calculated by the Strategy Pattern calculator.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private Long orderId;
    private Long userId;
    private String username;
    private Long productId;
    private String productName;
    private String categoryName;
    private BigDecimal unitPrice;
    private Integer orderAmount;
    private BigDecimal taxRate;
    private BigDecimal totalCost;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Detailed price breakdown (optional, included when detailed=true).
     * Shows all components: base price, tax, additional fees, discounts.
     */
    private PriceBreakdown priceBreakdown;

    /**
     * The calculator type used for this order's pricing.
     */
    private String calculatorType;

    /**
     * Factory method to create OrderResponse from Order entity.
     * Uses the simple calculation method in Order entity.
     *
     * @deprecated Use fromEntity(Order, PriceBreakdown) for detailed breakdown
     */
    @Deprecated
    public static OrderResponse fromEntity(Order order) {
        if (order == null) {
            return null;
        }

        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .userId(order.getUser() != null ? order.getUser().getUserId() : null)
                .username(order.getUser() != null ? order.getUser().getUsername() : null)
                .productId(order.getProduct() != null ? order.getProduct().getProductId() : null)
                .productName(order.getProduct() != null ? order.getProduct().getProductName() : null)
                .categoryName(order.getProduct() != null && order.getProduct().getProductCategory() != null
                        ? order.getProduct().getProductCategory().getCategoryName() : null)
                .unitPrice(order.getProduct() != null ? order.getProduct().getUnitPrice() : null)
                .orderAmount(order.getOrderAmount())
                .taxRate(order.getProduct() != null ? order.getProduct().getTaxRate() : null)
                .totalCost(order.calculateTotalCost())
                .status(order.getStatus() != null ? order.getStatus().name() : null)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    /**
     * Factory method to create OrderResponse with detailed price breakdown.
     * Uses the Strategy Pattern calculator for accurate pricing.
     *
     * @param order     the order entity
     * @param breakdown the calculated price breakdown
     * @return the order response with full breakdown
     */
    public static OrderResponse fromEntity(Order order, PriceBreakdown breakdown) {
        if (order == null) {
            return null;
        }

        OrderResponseBuilder builder = OrderResponse.builder()
                .orderId(order.getOrderId())
                .userId(order.getUser() != null ? order.getUser().getUserId() : null)
                .username(order.getUser() != null ? order.getUser().getUsername() : null)
                .productId(order.getProduct() != null ? order.getProduct().getProductId() : null)
                .productName(order.getProduct() != null ? order.getProduct().getProductName() : null)
                .categoryName(order.getProduct() != null && order.getProduct().getProductCategory() != null
                        ? order.getProduct().getProductCategory().getCategoryName() : null)
                .unitPrice(order.getProduct() != null ? order.getProduct().getUnitPrice() : null)
                .orderAmount(order.getOrderAmount())
                .status(order.getStatus() != null ? order.getStatus().name() : null)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt());

        if (breakdown != null) {
            builder.taxRate(breakdown.getTaxRate())
                    .totalCost(breakdown.getTotalCost())
                    .priceBreakdown(breakdown)
                    .calculatorType(breakdown.getCalculatorType());
        } else {
            // Fallback to simple calculation
            builder.taxRate(order.getProduct() != null ? order.getProduct().getTaxRate() : null)
                    .totalCost(order.calculateTotalCost());
        }

        return builder.build();
    }
}
