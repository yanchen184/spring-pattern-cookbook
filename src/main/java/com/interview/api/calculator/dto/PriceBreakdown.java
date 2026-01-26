package com.interview.api.calculator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Detailed breakdown of price calculation.
 * Shows all components that contribute to the final price.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceBreakdown {

    /**
     * Base price before any taxes or adjustments.
     * Calculated as: order_amount x unit_price
     */
    private BigDecimal basePrice;

    /**
     * Standard tax amount based on category tax rate.
     * Calculated as: basePrice x taxRate
     */
    private BigDecimal taxAmount;

    /**
     * The tax rate applied (as decimal, e.g., 0.05 for 5%)
     */
    private BigDecimal taxRate;

    /**
     * Additional fees (eco tax, handling fee, etc.)
     */
    @Builder.Default
    private BigDecimal additionalFees = BigDecimal.ZERO;

    /**
     * Discount amount (positive value subtracted from total)
     */
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /**
     * Discount percentage applied (if any)
     */
    @Builder.Default
    private BigDecimal discountRate = BigDecimal.ZERO;

    /**
     * Final total cost after all calculations.
     * = basePrice + taxAmount + additionalFees - discountAmount
     */
    private BigDecimal totalCost;

    /**
     * Description of all fee components for transparency.
     */
    @Builder.Default
    private List<FeeComponent> feeComponents = new ArrayList<>();

    /**
     * The calculator type that was used.
     */
    private String calculatorType;

    /**
     * Category name for reference.
     */
    private String categoryName;

    /**
     * Represents a single fee component in the breakdown.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FeeComponent {
        private String name;
        private String description;
        private BigDecimal amount;
        private BigDecimal rate;  // Optional: rate used to calculate this fee
    }

    /**
     * Add a fee component to the breakdown.
     */
    public void addFeeComponent(String name, String description, BigDecimal amount, BigDecimal rate) {
        if (this.feeComponents == null) {
            this.feeComponents = new ArrayList<>();
        }
        this.feeComponents.add(FeeComponent.builder()
                .name(name)
                .description(description)
                .amount(amount)
                .rate(rate)
                .build());
    }

    /**
     * Calculate and set the total cost from components.
     */
    public void calculateTotal() {
        this.totalCost = basePrice
                .add(taxAmount != null ? taxAmount : BigDecimal.ZERO)
                .add(additionalFees != null ? additionalFees : BigDecimal.ZERO)
                .subtract(discountAmount != null ? discountAmount : BigDecimal.ZERO);
    }
}
