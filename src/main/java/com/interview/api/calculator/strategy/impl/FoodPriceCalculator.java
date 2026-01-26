package com.interview.api.calculator.strategy.impl;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.calculator.strategy.AbstractPriceCalculator;
import com.interview.api.entity.Order;
import com.interview.api.entity.ProductCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Price calculator for Food category.
 * Food items typically have reduced tax rates or are tax-exempt
 * in many jurisdictions to make essential items more affordable.
 *
 * This calculator applies the category's configured tax rate but
 * caps it at a maximum reduced rate for food items.
 */
@Slf4j
@Component
public class FoodPriceCalculator extends AbstractPriceCalculator {

    private static final String CATEGORY_TYPE = "FOOD";

    /**
     * Maximum tax rate for food items (3%).
     * Even if the category has a higher rate configured,
     * food items will not exceed this rate.
     */
    private static final BigDecimal MAX_FOOD_TAX_RATE = new BigDecimal("0.03");

    @Override
    public String getCategoryType() {
        return CATEGORY_TYPE;
    }

    @Override
    protected BigDecimal calculateTax(BigDecimal basePrice, BigDecimal taxRate) {
        // Apply the lower of configured rate or max food tax rate
        BigDecimal effectiveRate = taxRate;
        if (taxRate != null && taxRate.compareTo(MAX_FOOD_TAX_RATE) > 0) {
            effectiveRate = MAX_FOOD_TAX_RATE;
            log.debug("Food tax rate capped from {} to {}", taxRate, MAX_FOOD_TAX_RATE);
        }
        return super.calculateTax(basePrice, effectiveRate);
    }

    @Override
    protected void addCustomFeeComponents(PriceBreakdown breakdown, BigDecimal basePrice,
                                          Order order, ProductCategory category) {
        BigDecimal configuredRate = category.getTaxRate();
        if (configuredRate != null && configuredRate.compareTo(MAX_FOOD_TAX_RATE) > 0) {
            // Update the breakdown to reflect the actual applied rate
            BigDecimal actualTax = basePrice.multiply(MAX_FOOD_TAX_RATE)
                    .setScale(MONEY_SCALE, ROUNDING_MODE);

            // Note: The parent class already added the tax component,
            // we add a note about the reduced rate
            breakdown.addFeeComponent(
                    "Tax Reduction",
                    String.format("Food tax capped at %.1f%% (original: %.1f%%)",
                            MAX_FOOD_TAX_RATE.multiply(BigDecimal.valueOf(100)),
                            configuredRate.multiply(BigDecimal.valueOf(100))),
                    BigDecimal.ZERO,  // This is informational, no additional amount
                    MAX_FOOD_TAX_RATE
            );

            // Recalculate tax amount in breakdown
            breakdown.setTaxAmount(actualTax);
            breakdown.setTaxRate(MAX_FOOD_TAX_RATE);
        }
    }

    @Override
    public int getPriority() {
        return 100;
    }
}
