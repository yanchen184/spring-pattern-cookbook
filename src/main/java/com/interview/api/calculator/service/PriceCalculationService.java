package com.interview.api.calculator.service;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.calculator.dto.PriceCalculationResult;
import com.interview.api.entity.Order;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service interface for price calculation operations.
 * Provides methods to calculate prices for orders using the appropriate
 * strategy based on product category.
 */
public interface PriceCalculationService {

    /**
     * Calculate the total cost for an order.
     *
     * @param order the order to calculate price for (must have product and category loaded)
     * @return the calculated total cost
     */
    BigDecimal calculateTotalCost(Order order);

    /**
     * Get detailed price breakdown for an order.
     *
     * @param order the order to get breakdown for
     * @return the price breakdown with all components
     */
    PriceBreakdown getPriceBreakdown(Order order);

    /**
     * Calculate price and get full result with breakdown.
     *
     * @param order the order to calculate price for
     * @return the calculation result
     */
    PriceCalculationResult calculateWithResult(Order order);

    /**
     * Calculate total cost for multiple orders.
     *
     * @param orders the orders to calculate prices for
     * @return list of calculation results
     */
    List<PriceCalculationResult> calculateBatch(List<Order> orders);

    /**
     * Get the calculator type that would be used for an order.
     *
     * @param order the order to check
     * @return the calculator type name
     */
    String getCalculatorType(Order order);

    /**
     * Get all registered calculator types.
     *
     * @return list of all available calculator types
     */
    List<String> getAvailableCalculatorTypes();
}
