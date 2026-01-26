package com.interview.api.calculator.service.impl;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.calculator.dto.PriceCalculationResult;
import com.interview.api.calculator.factory.PriceCalculatorFactory;
import com.interview.api.calculator.service.PriceCalculationService;
import com.interview.api.calculator.strategy.PriceCalculator;
import com.interview.api.entity.Order;
import com.interview.api.entity.Product;
import com.interview.api.entity.ProductCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of price calculation service.
 * Delegates to the appropriate price calculator based on product category.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceCalculationServiceImpl implements PriceCalculationService {

    private final PriceCalculatorFactory calculatorFactory;

    @Override
    public BigDecimal calculateTotalCost(Order order) {
        try {
            validateOrder(order);

            Product product = order.getProduct();
            ProductCategory category = product.getProductCategory();

            PriceCalculator calculator = calculatorFactory.getCalculator(category);
            BigDecimal totalCost = calculator.calculate(order, product, category);

            log.debug("Calculated total cost for order {}: {} using {}",
                    order.getOrderId(), totalCost, calculator.getCategoryType());

            return totalCost;
        } catch (Exception e) {
            log.error("Error calculating total cost for order {}: {}",
                    order != null ? order.getOrderId() : "null", e.getMessage());
            throw new RuntimeException("Failed to calculate price: " + e.getMessage(), e);
        }
    }

    @Override
    public PriceBreakdown getPriceBreakdown(Order order) {
        try {
            validateOrder(order);

            Product product = order.getProduct();
            ProductCategory category = product.getProductCategory();

            PriceCalculator calculator = calculatorFactory.getCalculator(category);
            PriceBreakdown breakdown = calculator.getBreakdown(order, product, category);

            log.debug("Generated price breakdown for order {}: total={}, calculator={}",
                    order.getOrderId(), breakdown.getTotalCost(), calculator.getCategoryType());

            return breakdown;
        } catch (Exception e) {
            log.error("Error generating price breakdown for order {}: {}",
                    order != null ? order.getOrderId() : "null", e.getMessage());
            throw new RuntimeException("Failed to generate price breakdown: " + e.getMessage(), e);
        }
    }

    @Override
    public PriceCalculationResult calculateWithResult(Order order) {
        try {
            validateOrder(order);

            Product product = order.getProduct();
            ProductCategory category = product.getProductCategory();

            PriceCalculator calculator = calculatorFactory.getCalculator(category);
            PriceBreakdown breakdown = calculator.getBreakdown(order, product, category);

            return PriceCalculationResult.builder()
                    .totalCost(breakdown.getTotalCost())
                    .breakdown(breakdown)
                    .success(true)
                    .orderId(order.getOrderId())
                    .productId(product.getProductId())
                    .build();

        } catch (Exception e) {
            log.error("Error calculating price for order {}: {}",
                    order != null ? order.getOrderId() : "null", e.getMessage());

            return PriceCalculationResult.failure(
                    e.getMessage(),
                    order != null ? order.getOrderId() : null,
                    order != null && order.getProduct() != null ? order.getProduct().getProductId() : null
            );
        }
    }

    @Override
    public List<PriceCalculationResult> calculateBatch(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return List.of();
        }

        return orders.stream()
                .map(this::calculateWithResult)
                .collect(Collectors.toList());
    }

    @Override
    public String getCalculatorType(Order order) {
        if (order == null || order.getProduct() == null || order.getProduct().getProductCategory() == null) {
            return calculatorFactory.getDefaultCalculator().getCategoryType();
        }

        ProductCategory category = order.getProduct().getProductCategory();
        PriceCalculator calculator = calculatorFactory.getCalculator(category);
        return calculator.getCategoryType();
    }

    @Override
    public List<String> getAvailableCalculatorTypes() {
        return calculatorFactory.getRegisteredTypes();
    }

    /**
     * Validate that order has all required data for calculation.
     */
    private void validateOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (order.getProduct() == null) {
            throw new IllegalArgumentException("Order must have a product");
        }
        if (order.getProduct().getProductCategory() == null) {
            throw new IllegalArgumentException("Product must have a category");
        }
        if (order.getOrderAmount() == null || order.getOrderAmount() <= 0) {
            throw new IllegalArgumentException("Order amount must be positive");
        }
        if (order.getProduct().getUnitPrice() == null) {
            throw new IllegalArgumentException("Product must have a unit price");
        }
    }
}
