package com.interview.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO for user orders with summary information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserOrdersResponse {

    private Long userId;
    private String username;
    private int totalOrders;
    private BigDecimal totalAmount;
    private List<OrderResponse> orders;

    /**
     * Calculate total amount from all orders
     */
    public static BigDecimal calculateTotalAmount(List<OrderResponse> orders) {
        if (orders == null || orders.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return orders.stream()
                .map(OrderResponse::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
