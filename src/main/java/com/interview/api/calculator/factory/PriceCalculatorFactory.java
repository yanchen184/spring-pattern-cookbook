package com.interview.api.calculator.factory;

import com.interview.api.calculator.strategy.PriceCalculator;
import com.interview.api.calculator.strategy.impl.DefaultPriceCalculator;
import com.interview.api.entity.ProductCategory;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Factory for obtaining the appropriate price calculator for a product category.
 *
 * This factory uses Spring's dependency injection to auto-discover all
 * PriceCalculator implementations. When a calculator is requested for a
 * category, it finds the most appropriate one based on:
 * 1. Whether the calculator supports the category
 * 2. The calculator's priority (higher priority wins)
 *
 * This design follows the Open-Closed Principle - adding a new category
 * calculator requires only creating a new @Component class that implements
 * PriceCalculator, without modifying this factory.
 */
@Slf4j
@Component
public class PriceCalculatorFactory {

    /**
     * All registered price calculators, injected by Spring.
     * Sorted by priority (highest first).
     */
    private final List<PriceCalculator> calculators;

    /**
     * Default calculator used as fallback.
     */
    private final PriceCalculator defaultCalculator;

    /**
     * Cache for category -> calculator mapping.
     * Uses category name as key for quick lookup.
     */
    private final Map<String, PriceCalculator> calculatorCache = new ConcurrentHashMap<>();

    /**
     * Constructor with Spring auto-injection of all PriceCalculator beans.
     *
     * @param calculators all PriceCalculator implementations found by Spring
     */
    public PriceCalculatorFactory(List<PriceCalculator> calculators) {
        // Sort by priority (highest first), exclude default calculator
        this.calculators = calculators.stream()
                .sorted(Comparator.comparingInt(PriceCalculator::getPriority).reversed())
                .toList();

        // Find or create default calculator
        this.defaultCalculator = calculators.stream()
                .filter(c -> c instanceof DefaultPriceCalculator)
                .findFirst()
                .orElseGet(DefaultPriceCalculator::new);
    }

    @PostConstruct
    public void init() {
        log.info("PriceCalculatorFactory initialized with {} calculators:", calculators.size());
        calculators.forEach(calc ->
                log.info("  - {} (priority: {})", calc.getCategoryType(), calc.getPriority())
        );
    }

    /**
     * Get the appropriate calculator for a product category.
     *
     * @param category the product category
     * @return the calculator for this category, or default if none matches
     */
    public PriceCalculator getCalculator(ProductCategory category) {
        if (category == null) {
            log.warn("Null category provided, using default calculator");
            return defaultCalculator;
        }

        String categoryName = category.getCategoryName();
        if (categoryName == null) {
            log.warn("Category has null name, using default calculator");
            return defaultCalculator;
        }

        // Check cache first
        return calculatorCache.computeIfAbsent(categoryName.toUpperCase(), key -> {
            PriceCalculator found = findCalculator(category);
            log.debug("Cached calculator for category '{}': {}", key, found.getCategoryType());
            return found;
        });
    }

    /**
     * Find the most appropriate calculator for a category.
     * Searches through sorted calculators and returns the first one that supports the category.
     *
     * @param category the product category
     * @return the matching calculator or default
     */
    private PriceCalculator findCalculator(ProductCategory category) {
        for (PriceCalculator calculator : calculators) {
            // Skip default calculator in the search - it's our fallback
            if (calculator instanceof DefaultPriceCalculator) {
                continue;
            }

            if (calculator.supports(category)) {
                log.debug("Found calculator '{}' for category '{}'",
                        calculator.getCategoryType(), category.getCategoryName());
                return calculator;
            }
        }

        log.debug("No specific calculator found for category '{}', using default",
                category.getCategoryName());
        return defaultCalculator;
    }

    /**
     * Get the default calculator.
     *
     * @return the default price calculator
     */
    public PriceCalculator getDefaultCalculator() {
        return defaultCalculator;
    }

    /**
     * Get all registered calculator types.
     * Useful for documentation and debugging.
     *
     * @return list of all registered category types
     */
    public List<String> getRegisteredTypes() {
        return calculators.stream()
                .map(PriceCalculator::getCategoryType)
                .toList();
    }

    /**
     * Clear the calculator cache.
     * Useful when category configurations change at runtime.
     */
    public void clearCache() {
        calculatorCache.clear();
        log.info("Calculator cache cleared");
    }

    /**
     * Check if a specific calculator type is registered.
     *
     * @param categoryType the category type to check
     * @return true if a calculator for this type exists
     */
    public boolean hasCalculatorFor(String categoryType) {
        if (categoryType == null) {
            return false;
        }
        return calculators.stream()
                .anyMatch(c -> categoryType.equalsIgnoreCase(c.getCategoryType()));
    }
}
