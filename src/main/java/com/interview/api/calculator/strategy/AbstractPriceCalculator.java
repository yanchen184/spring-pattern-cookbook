package com.interview.api.calculator.strategy;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.entity.Order;
import com.interview.api.entity.Product;
import com.interview.api.entity.ProductCategory;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Abstract base class for price calculators.
 * Provides common calculation logic that can be shared across different strategies.
 * Subclasses can override specific methods to customize behavior.
 */
@Slf4j
public abstract class AbstractPriceCalculator implements PriceCalculator {

    /**
     * Default scale for monetary calculations.
     */
    protected static final int MONEY_SCALE = 2;

    /**
     * Default rounding mode for monetary calculations.
     */
    protected static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    @Override
    public BigDecimal calculate(Order order, Product product, ProductCategory category) {
        validateInputs(order, product, category);

        BigDecimal basePrice = calculateBasePrice(order.getOrderAmount(), product.getUnitPrice());
        BigDecimal taxAmount = calculateTax(basePrice, category.getTaxRate());
        BigDecimal additionalFees = calculateAdditionalFees(basePrice, order, category);
        BigDecimal discount = calculateDiscount(basePrice, order, category);

        BigDecimal total = basePrice
                .add(taxAmount)
                .add(additionalFees)
                .subtract(discount)
                .setScale(MONEY_SCALE, ROUNDING_MODE);

        log.debug("Calculated price for {} - base: {}, tax: {}, fees: {}, discount: {}, total: {}",
                getCategoryType(), basePrice, taxAmount, additionalFees, discount, total);

        return total;
    }

    @Override
    public PriceBreakdown getBreakdown(Order order, Product product, ProductCategory category) {
        validateInputs(order, product, category);

        BigDecimal basePrice = calculateBasePrice(order.getOrderAmount(), product.getUnitPrice());
        BigDecimal taxAmount = calculateTax(basePrice, category.getTaxRate());
        BigDecimal additionalFees = calculateAdditionalFees(basePrice, order, category);
        BigDecimal discount = calculateDiscount(basePrice, order, category);
        BigDecimal discountRate = getDiscountRate(order, category);

        PriceBreakdown breakdown = PriceBreakdown.builder()
                .basePrice(basePrice.setScale(MONEY_SCALE, ROUNDING_MODE))
                .taxAmount(taxAmount.setScale(MONEY_SCALE, ROUNDING_MODE))
                .taxRate(category.getTaxRate())
                .additionalFees(additionalFees.setScale(MONEY_SCALE, ROUNDING_MODE))
                .discountAmount(discount.setScale(MONEY_SCALE, ROUNDING_MODE))
                .discountRate(discountRate)
                .calculatorType(getCategoryType())
                .categoryName(category.getCategoryName())
                .build();

        // Add standard tax component
        breakdown.addFeeComponent(
                "Standard Tax",
                String.format("%.2f%% tax rate", category.getTaxRate().multiply(BigDecimal.valueOf(100))),
                taxAmount.setScale(MONEY_SCALE, ROUNDING_MODE),
                category.getTaxRate()
        );

        // Allow subclasses to add their specific fee components
        addCustomFeeComponents(breakdown, basePrice, order, category);

        // Calculate total
        breakdown.calculateTotal();

        return breakdown;
    }

    /**
     * Validate input parameters.
     *
     * @throws IllegalArgumentException if any required parameter is null
     */
    protected void validateInputs(Order order, Product product, ProductCategory category) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (category == null) {
            throw new IllegalArgumentException("ProductCategory cannot be null");
        }
        if (order.getOrderAmount() == null || order.getOrderAmount() <= 0) {
            throw new IllegalArgumentException("Order amount must be positive");
        }
        if (product.getUnitPrice() == null || product.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unit price must be positive");
        }
    }

    /**
     * Calculate base price: order_amount x unit_price
     *
     * @param amount    the order quantity
     * @param unitPrice the price per unit
     * @return the base price
     */
    protected BigDecimal calculateBasePrice(Integer amount, BigDecimal unitPrice) {
        return unitPrice.multiply(BigDecimal.valueOf(amount));
    }

    /**
     * Calculate tax amount: basePrice x taxRate
     *
     * @param basePrice the base price
     * @param taxRate   the tax rate as decimal (e.g., 0.05 for 5%)
     * @return the tax amount
     */
    protected BigDecimal calculateTax(BigDecimal basePrice, BigDecimal taxRate) {
        if (taxRate == null) {
            return BigDecimal.ZERO;
        }
        return basePrice.multiply(taxRate);
    }

    /**
     * Calculate additional fees (override in subclasses).
     * Default implementation returns zero.
     *
     * @param basePrice the base price for reference
     * @param order     the order for context
     * @param category  the category for rules
     * @return additional fees amount
     */
    protected BigDecimal calculateAdditionalFees(BigDecimal basePrice, Order order, ProductCategory category) {
        return BigDecimal.ZERO;
    }

    /**
     * Calculate discount amount (override in subclasses).
     * Default implementation returns zero.
     *
     * @param basePrice the base price for reference
     * @param order     the order for context
     * @param category  the category for rules
     * @return discount amount (positive value)
     */
    protected BigDecimal calculateDiscount(BigDecimal basePrice, Order order, ProductCategory category) {
        return BigDecimal.ZERO;
    }

    /**
     * Get the discount rate applied (override in subclasses).
     * Default implementation returns zero.
     *
     * @param order    the order for context
     * @param category the category for rules
     * @return discount rate as decimal
     */
    protected BigDecimal getDiscountRate(Order order, ProductCategory category) {
        return BigDecimal.ZERO;
    }

    /**
     * Add custom fee components to the breakdown (override in subclasses).
     * Called during getBreakdown to add category-specific fee details.
     *
     * @param breakdown the breakdown to add components to
     * @param basePrice the base price for reference
     * @param order     the order for context
     * @param category  the category for rules
     */
    protected void addCustomFeeComponents(PriceBreakdown breakdown, BigDecimal basePrice,
                                          Order order, ProductCategory category) {
        // Default: no additional components
    }

    @Override
    public boolean supports(ProductCategory category) {
        if (category == null || category.getCategoryName() == null) {
            return false;
        }
        return getCategoryType().equalsIgnoreCase(category.getCategoryName());
    }
}
