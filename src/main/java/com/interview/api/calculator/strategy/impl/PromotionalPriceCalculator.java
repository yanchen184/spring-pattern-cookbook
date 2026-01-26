package com.interview.api.calculator.strategy.impl;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.calculator.strategy.AbstractPriceCalculator;
import com.interview.api.entity.Order;
import com.interview.api.entity.ProductCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Price calculator for Promotional category.
 * Applies automatic discounts based on order quantity.
 *
 * Promotional items feature tiered discounts:
 * - 5+ items: 5% discount
 * - 10+ items: 10% discount
 * - 20+ items: 15% discount
 */
@Slf4j
@Component
public class PromotionalPriceCalculator extends AbstractPriceCalculator {

    private static final String CATEGORY_TYPE = "PROMOTIONAL";

    /**
     * Discount tiers based on quantity.
     */
    private static final int TIER1_QUANTITY = 5;
    private static final int TIER2_QUANTITY = 10;
    private static final int TIER3_QUANTITY = 20;

    private static final BigDecimal TIER1_DISCOUNT = new BigDecimal("0.05");  // 5%
    private static final BigDecimal TIER2_DISCOUNT = new BigDecimal("0.10");  // 10%
    private static final BigDecimal TIER3_DISCOUNT = new BigDecimal("0.15");  // 15%

    @Override
    public String getCategoryType() {
        return CATEGORY_TYPE;
    }

    @Override
    protected BigDecimal calculateDiscount(BigDecimal basePrice, Order order, ProductCategory category) {
        BigDecimal discountRate = getDiscountRate(order, category);
        if (discountRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discount = basePrice.multiply(discountRate);
            log.debug("Promotional discount applied: {} ({}% of {}, quantity: {})",
                    discount, discountRate.multiply(BigDecimal.valueOf(100)),
                    basePrice, order.getOrderAmount());
            return discount;
        }
        return BigDecimal.ZERO;
    }

    @Override
    protected BigDecimal getDiscountRate(Order order, ProductCategory category) {
        int quantity = order.getOrderAmount();

        if (quantity >= TIER3_QUANTITY) {
            return TIER3_DISCOUNT;
        } else if (quantity >= TIER2_QUANTITY) {
            return TIER2_DISCOUNT;
        } else if (quantity >= TIER1_QUANTITY) {
            return TIER1_DISCOUNT;
        }

        return BigDecimal.ZERO;
    }

    @Override
    protected void addCustomFeeComponents(PriceBreakdown breakdown, BigDecimal basePrice,
                                          Order order, ProductCategory category) {
        int quantity = order.getOrderAmount();
        BigDecimal discountRate = getDiscountRate(order, category);

        if (discountRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discount = basePrice.multiply(discountRate)
                    .setScale(MONEY_SCALE, ROUNDING_MODE);

            String tierDescription = getTierDescription(quantity);
            breakdown.addFeeComponent(
                    "Quantity Discount",
                    tierDescription,
                    discount.negate(),  // Negative to indicate savings
                    discountRate
            );
        } else {
            breakdown.addFeeComponent(
                    "Quantity Discount",
                    String.format("Order %d+ items to unlock 5%% discount", TIER1_QUANTITY),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }
    }

    private String getTierDescription(int quantity) {
        if (quantity >= TIER3_QUANTITY) {
            return String.format("%.0f%% discount for ordering %d+ items",
                    TIER3_DISCOUNT.multiply(BigDecimal.valueOf(100)), TIER3_QUANTITY);
        } else if (quantity >= TIER2_QUANTITY) {
            return String.format("%.0f%% discount for ordering %d+ items (%.0f%% at %d+)",
                    TIER2_DISCOUNT.multiply(BigDecimal.valueOf(100)), TIER2_QUANTITY,
                    TIER3_DISCOUNT.multiply(BigDecimal.valueOf(100)), TIER3_QUANTITY);
        } else {
            return String.format("%.0f%% discount for ordering %d+ items (%.0f%% at %d+)",
                    TIER1_DISCOUNT.multiply(BigDecimal.valueOf(100)), TIER1_QUANTITY,
                    TIER2_DISCOUNT.multiply(BigDecimal.valueOf(100)), TIER2_QUANTITY);
        }
    }

    @Override
    public int getPriority() {
        return 100;
    }
}
