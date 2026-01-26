package com.interview.api.calculator.strategy.impl;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.calculator.strategy.AbstractPriceCalculator;
import com.interview.api.entity.Order;
import com.interview.api.entity.ProductCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Price calculator for Luxury category.
 * Luxury items are subject to additional luxury tax on top of standard tax.
 *
 * Many countries impose luxury taxes on high-end goods like jewelry,
 * designer items, and premium products to generate revenue and
 * discourage excessive consumption.
 */
@Slf4j
@Component
public class LuxuryPriceCalculator extends AbstractPriceCalculator {

    private static final String CATEGORY_TYPE = "LUXURY";

    /**
     * Luxury tax surcharge rate (10%).
     * Applied on top of the standard tax rate.
     */
    private static final BigDecimal LUXURY_TAX_RATE = new BigDecimal("0.10");

    /**
     * Threshold above which luxury tax applies.
     * Items with base price below this are exempt from luxury tax.
     */
    private static final BigDecimal LUXURY_THRESHOLD = new BigDecimal("1000.00");

    @Override
    public String getCategoryType() {
        return CATEGORY_TYPE;
    }

    @Override
    protected BigDecimal calculateAdditionalFees(BigDecimal basePrice, Order order, ProductCategory category) {
        // Only apply luxury tax if base price exceeds threshold
        if (basePrice.compareTo(LUXURY_THRESHOLD) > 0) {
            BigDecimal luxuryTax = basePrice.multiply(LUXURY_TAX_RATE);
            log.debug("Luxury tax applied: {} ({}% of {}, threshold: {})",
                    luxuryTax, LUXURY_TAX_RATE.multiply(BigDecimal.valueOf(100)),
                    basePrice, LUXURY_THRESHOLD);
            return luxuryTax;
        }

        log.debug("Luxury tax not applied: base price {} below threshold {}",
                basePrice, LUXURY_THRESHOLD);
        return BigDecimal.ZERO;
    }

    @Override
    protected void addCustomFeeComponents(PriceBreakdown breakdown, BigDecimal basePrice,
                                          Order order, ProductCategory category) {
        if (basePrice.compareTo(LUXURY_THRESHOLD) > 0) {
            BigDecimal luxuryTax = basePrice.multiply(LUXURY_TAX_RATE)
                    .setScale(MONEY_SCALE, ROUNDING_MODE);

            breakdown.addFeeComponent(
                    "Luxury Tax",
                    String.format("%.0f%% surcharge on luxury items (threshold: $%.2f)",
                            LUXURY_TAX_RATE.multiply(BigDecimal.valueOf(100)),
                            LUXURY_THRESHOLD),
                    luxuryTax,
                    LUXURY_TAX_RATE
            );
        } else {
            breakdown.addFeeComponent(
                    "Luxury Tax Exempt",
                    String.format("Base price below threshold of $%.2f", LUXURY_THRESHOLD),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }
    }

    @Override
    public int getPriority() {
        return 100;
    }
}
