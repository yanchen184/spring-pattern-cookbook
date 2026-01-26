package com.interview.api.calculator.strategy;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.entity.Order;
import com.interview.api.entity.Product;
import com.interview.api.entity.ProductCategory;

import java.math.BigDecimal;

/**
 * Strategy interface for price calculation.
 * Different product categories can have different pricing strategies
 * (e.g., different tax rates, eco taxes, discounts, additional fees).
 *
 * This follows the Strategy Pattern, allowing easy extension for new
 * category types without modifying existing code (Open-Closed Principle).
 */
public interface PriceCalculator {

    /**
     * Calculate the total cost for an order.
     * Basic formula: order_amount x unit_price x (1 + tax_rate)
     * Implementations may add additional calculations (eco tax, discounts, etc.)
     *
     * @param order    the order containing amount information
     * @param product  the product with unit price
     * @param category the product category with tax rate and other rules
     * @return the calculated total cost
     */
    BigDecimal calculate(Order order, Product product, ProductCategory category);

    /**
     * Get detailed price breakdown including all components.
     * Useful for displaying itemized pricing to customers.
     *
     * @param order    the order containing amount information
     * @param product  the product with unit price
     * @param category the product category with tax rate and other rules
     * @return detailed breakdown of all price components
     */
    PriceBreakdown getBreakdown(Order order, Product product, ProductCategory category);

    /**
     * Get the category type this calculator handles.
     * Used for factory registration and debugging.
     *
     * @return the category type identifier (e.g., "ELECTRONICS", "FOOD")
     */
    String getCategoryType();

    /**
     * Check if this calculator supports the given category.
     * Used by the factory to find the appropriate calculator.
     *
     * @param category the product category to check
     * @return true if this calculator can handle the category
     */
    boolean supports(ProductCategory category);

    /**
     * Get the priority of this calculator.
     * Higher priority calculators are checked first.
     * Useful when multiple calculators might support a category.
     *
     * @return the priority value (higher = checked first)
     */
    default int getPriority() {
        return 0;
    }
}
