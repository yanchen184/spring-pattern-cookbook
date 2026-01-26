package com.interview.api.calculator.strategy.impl;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.calculator.strategy.AbstractPriceCalculator;
import com.interview.api.entity.Order;
import com.interview.api.entity.ProductCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Price calculator for Electronics category.
 * Applies an additional eco-tax (environmental tax) on top of standard tax.
 *
 * Many countries impose eco-taxes on electronics to fund recycling programs
 * and environmental initiatives for electronic waste management.
 */
@Slf4j
@Component
public class ElectronicsPriceCalculator extends AbstractPriceCalculator {

    private static final String CATEGORY_TYPE = "ELECTRONICS";

    /**
     * Eco-tax rate for electronics (2%)
     * This covers e-waste recycling and environmental compliance costs.
     */
    private static final BigDecimal ECO_TAX_RATE = new BigDecimal("0.02");

    @Override
    public String getCategoryType() {
        return CATEGORY_TYPE;
    }

    @Override
    protected BigDecimal calculateAdditionalFees(BigDecimal basePrice, Order order, ProductCategory category) {
        // Calculate eco-tax based on base price
        BigDecimal ecoTax = basePrice.multiply(ECO_TAX_RATE);
        log.debug("Electronics eco-tax calculated: {} ({}% of {})",
                ecoTax, ECO_TAX_RATE.multiply(BigDecimal.valueOf(100)), basePrice);
        return ecoTax;
    }

    @Override
    protected void addCustomFeeComponents(PriceBreakdown breakdown, BigDecimal basePrice,
                                          Order order, ProductCategory category) {
        BigDecimal ecoTax = basePrice.multiply(ECO_TAX_RATE)
                .setScale(MONEY_SCALE, ROUNDING_MODE);

        breakdown.addFeeComponent(
                "Eco-Tax",
                "Environmental tax for electronics recycling program",
                ecoTax,
                ECO_TAX_RATE
        );
    }

    @Override
    public int getPriority() {
        return 100;
    }
}
