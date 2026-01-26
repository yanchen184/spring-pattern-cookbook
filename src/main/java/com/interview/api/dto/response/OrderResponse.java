package com.interview.api.dto.response;

import com.interview.api.entity.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for Order entity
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
    private BigDecimal unitPrice;
    private Integer orderAmount;
    private BigDecimal taxRate;
    private BigDecimal totalCost;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Factory method to create OrderResponse from Order entity
     */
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
                .unitPrice(order.getProduct() != null ? order.getProduct().getUnitPrice() : null)
                .orderAmount(order.getOrderAmount())
                .taxRate(order.getProduct() != null ? order.getProduct().getTaxRate() : null)
                .totalCost(order.calculateTotalCost())
                .status(order.getStatus() != null ? order.getStatus().name() : null)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
