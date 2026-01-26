package com.interview.api.calculator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Result of a price calculation request.
 * Contains both the calculated total and the detailed breakdown.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceCalculationResult {

    /**
     * The final calculated total cost.
     */
    private BigDecimal totalCost;

    /**
     * Detailed breakdown of all price components.
     */
    private PriceBreakdown breakdown;

    /**
     * Whether the calculation was successful.
     */
    @Builder.Default
    private boolean success = true;

    /**
     * Error message if calculation failed.
     */
    private String errorMessage;

    /**
     * Order ID for reference.
     */
    private Long orderId;

    /**
     * Product ID for reference.
     */
    private Long productId;

    /**
     * Create a successful result.
     */
    public static PriceCalculationResult success(BigDecimal totalCost, PriceBreakdown breakdown) {
        return PriceCalculationResult.builder()
                .totalCost(totalCost)
                .breakdown(breakdown)
                .success(true)
                .build();
    }

    /**
     * Create a failed result with error message.
     */
    public static PriceCalculationResult failure(String errorMessage) {
        return PriceCalculationResult.builder()
                .success(false)
                .errorMessage(errorMessage)
                .build();
    }

    /**
     * Create a failed result with error message and context.
     */
    public static PriceCalculationResult failure(String errorMessage, Long orderId, Long productId) {
        return PriceCalculationResult.builder()
                .success(false)
                .errorMessage(errorMessage)
                .orderId(orderId)
                .productId(productId)
                .build();
    }
}
