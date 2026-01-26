package com.interview.api.calculator.strategy.impl;

import com.interview.api.calculator.strategy.AbstractPriceCalculator;
import com.interview.api.entity.ProductCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Default price calculator for categories without specific rules.
 * Uses the standard formula: order_amount x unit_price x (1 + tax_rate)
 *
 * This calculator has the lowest priority and serves as a fallback
 * when no specific calculator matches the category.
 */
@Slf4j
@Component
public class DefaultPriceCalculator extends AbstractPriceCalculator {

    private static final String CATEGORY_TYPE = "DEFAULT";

    @Override
    public String getCategoryType() {
        return CATEGORY_TYPE;
    }

    @Override
    public boolean supports(ProductCategory category) {
        // Default calculator supports all categories as fallback
        // It should only be used when no other calculator matches
        return true;
    }

    @Override
    public int getPriority() {
        // Lowest priority - only used as fallback
        return Integer.MIN_VALUE;
    }
}
