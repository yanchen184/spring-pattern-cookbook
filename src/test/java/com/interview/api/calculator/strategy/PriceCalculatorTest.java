package com.interview.api.calculator.strategy;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.calculator.strategy.impl.*;
import com.interview.api.entity.Order;
import com.interview.api.entity.Product;
import com.interview.api.entity.ProductCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Price Calculator Strategy Pattern implementations.
 * Tests each calculator type with various scenarios.
 */
class PriceCalculatorTest {

    private Order order;
    private Product product;
    private ProductCategory category;

    @BeforeEach
    void setUp() {
        category = ProductCategory.builder()
                .categoryId(1L)
                .categoryName("Test Category")
                .taxRate(new BigDecimal("0.10"))  // 10% tax
                .build();

        product = Product.builder()
                .productId(1L)
                .productName("Test Product")
                .unitPrice(new BigDecimal("100.00"))
                .productCategory(category)
                .build();

        order = Order.builder()
                .orderId(1L)
                .orderAmount(1)
                .product(product)
                .build();
    }

    @Nested
    @DisplayName("DefaultPriceCalculator Tests")
    class DefaultCalculatorTests {

        private DefaultPriceCalculator calculator;

        @BeforeEach
        void setUp() {
            calculator = new DefaultPriceCalculator();
        }

        @Test
        @DisplayName("Should calculate basic price with tax")
        void shouldCalculateBasicPriceWithTax() {
            // Given: 1 x $100 with 10% tax
            // Expected: $100 * (1 + 0.10) = $110.00

            BigDecimal result = calculator.calculate(order, product, category);

            assertEquals(new BigDecimal("110.00"), result);
        }

        @Test
        @DisplayName("Should calculate price for multiple items")
        void shouldCalculatePriceForMultipleItems() {
            // Given: 5 x $100 with 10% tax
            order.setOrderAmount(5);

            BigDecimal result = calculator.calculate(order, product, category);

            // $500 * 1.10 = $550.00
            assertEquals(new BigDecimal("550.00"), result);
        }

        @Test
        @DisplayName("Should support all categories as fallback")
        void shouldSupportAllCategories() {
            assertTrue(calculator.supports(category));

            category.setCategoryName("AnyRandomCategory");
            assertTrue(calculator.supports(category));
        }

        @Test
        @DisplayName("Should have lowest priority")
        void shouldHaveLowestPriority() {
            assertEquals(Integer.MIN_VALUE, calculator.getPriority());
        }
    }

    @Nested
    @DisplayName("ElectronicsPriceCalculator Tests")
    class ElectronicsCalculatorTests {

        private ElectronicsPriceCalculator calculator;

        @BeforeEach
        void setUp() {
            calculator = new ElectronicsPriceCalculator();
            category.setCategoryName("Electronics");
        }

        @Test
        @DisplayName("Should add eco-tax of 2%")
        void shouldAddEcoTax() {
            // Given: 1 x $100 with 10% tax + 2% eco-tax
            // Expected: $100 + $10 (tax) + $2 (eco) = $112.00

            BigDecimal result = calculator.calculate(order, product, category);

            assertEquals(new BigDecimal("112.00"), result);
        }

        @Test
        @DisplayName("Should include eco-tax in breakdown")
        void shouldIncludeEcoTaxInBreakdown() {
            PriceBreakdown breakdown = calculator.getBreakdown(order, product, category);

            assertEquals(new BigDecimal("100.00"), breakdown.getBasePrice());
            assertEquals(new BigDecimal("10.00"), breakdown.getTaxAmount());
            assertEquals(new BigDecimal("2.00"), breakdown.getAdditionalFees());
            assertEquals(new BigDecimal("112.00"), breakdown.getTotalCost());

            // Check eco-tax component exists
            assertTrue(breakdown.getFeeComponents().stream()
                    .anyMatch(fc -> "Eco-Tax".equals(fc.getName())));
        }

        @Test
        @DisplayName("Should only support Electronics category")
        void shouldOnlySupportElectronicsCategory() {
            assertTrue(calculator.supports(category));

            category.setCategoryName("Clothing");
            assertFalse(calculator.supports(category));
        }
    }

    @Nested
    @DisplayName("FoodPriceCalculator Tests")
    class FoodCalculatorTests {

        private FoodPriceCalculator calculator;

        @BeforeEach
        void setUp() {
            calculator = new FoodPriceCalculator();
            category.setCategoryName("Food");
        }

        @Test
        @DisplayName("Should cap tax rate at 3%")
        void shouldCapTaxRateAt3Percent() {
            // Given: category has 10% tax, but food should cap at 3%
            // Expected: $100 + $3 (capped tax) = $103.00

            BigDecimal result = calculator.calculate(order, product, category);

            assertEquals(new BigDecimal("103.00"), result);
        }

        @Test
        @DisplayName("Should use configured rate if below cap")
        void shouldUseConfiguredRateIfBelowCap() {
            // Given: category has 2% tax (below 3% cap)
            category.setTaxRate(new BigDecimal("0.02"));

            BigDecimal result = calculator.calculate(order, product, category);

            // $100 + $2 = $102.00
            assertEquals(new BigDecimal("102.00"), result);
        }

        @Test
        @DisplayName("Should reflect capped rate in breakdown")
        void shouldReflectCappedRateInBreakdown() {
            PriceBreakdown breakdown = calculator.getBreakdown(order, product, category);

            assertEquals(new BigDecimal("0.03"), breakdown.getTaxRate());
            assertEquals(new BigDecimal("3.00"), breakdown.getTaxAmount());
        }
    }

    @Nested
    @DisplayName("LuxuryPriceCalculator Tests")
    class LuxuryCalculatorTests {

        private LuxuryPriceCalculator calculator;

        @BeforeEach
        void setUp() {
            calculator = new LuxuryPriceCalculator();
            category.setCategoryName("Luxury");
            category.setTaxRate(new BigDecimal("0.08"));  // 8% base tax
        }

        @Test
        @DisplayName("Should add 10% luxury tax for items over $1000")
        void shouldAddLuxuryTaxForExpensiveItems() {
            // Given: 1 x $2500 with 8% tax + 10% luxury tax
            product.setUnitPrice(new BigDecimal("2500.00"));

            BigDecimal result = calculator.calculate(order, product, category);

            // $2500 + $200 (8% tax) + $250 (10% luxury) = $2950.00
            assertEquals(new BigDecimal("2950.00"), result);
        }

        @Test
        @DisplayName("Should not add luxury tax for items under $1000")
        void shouldNotAddLuxuryTaxForCheapItems() {
            // Given: 1 x $500 with 8% tax (no luxury tax)
            product.setUnitPrice(new BigDecimal("500.00"));

            BigDecimal result = calculator.calculate(order, product, category);

            // $500 + $40 (8% tax) = $540.00
            assertEquals(new BigDecimal("540.00"), result);
        }

        @Test
        @DisplayName("Should include luxury tax info in breakdown")
        void shouldIncludeLuxuryTaxInfoInBreakdown() {
            product.setUnitPrice(new BigDecimal("2500.00"));
            PriceBreakdown breakdown = calculator.getBreakdown(order, product, category);

            assertTrue(breakdown.getFeeComponents().stream()
                    .anyMatch(fc -> "Luxury Tax".equals(fc.getName())));
        }
    }

    @Nested
    @DisplayName("PromotionalPriceCalculator Tests")
    class PromotionalCalculatorTests {

        private PromotionalPriceCalculator calculator;

        @BeforeEach
        void setUp() {
            calculator = new PromotionalPriceCalculator();
            category.setCategoryName("Promotional");
            category.setTaxRate(new BigDecimal("0.05"));  // 5% tax
        }

        @Test
        @DisplayName("Should not apply discount for quantity < 5")
        void shouldNotApplyDiscountForSmallQuantity() {
            // Given: 3 x $100 with 5% tax, no discount
            order.setOrderAmount(3);

            BigDecimal result = calculator.calculate(order, product, category);

            // $300 + $15 (5% tax) = $315.00
            assertEquals(new BigDecimal("315.00"), result);
        }

        @Test
        @DisplayName("Should apply 5% discount for quantity >= 5")
        void shouldApply5PercentDiscountForQuantity5() {
            // Given: 5 x $100 with 5% tax, 5% discount
            order.setOrderAmount(5);

            BigDecimal result = calculator.calculate(order, product, category);

            // Base: $500
            // Tax: $25
            // Discount: $25 (5% of $500)
            // Total: $500 + $25 - $25 = $500.00
            assertEquals(new BigDecimal("500.00"), result);
        }

        @Test
        @DisplayName("Should apply 10% discount for quantity >= 10")
        void shouldApply10PercentDiscountForQuantity10() {
            // Given: 10 x $100 with 5% tax, 10% discount
            order.setOrderAmount(10);

            BigDecimal result = calculator.calculate(order, product, category);

            // Base: $1000
            // Tax: $50
            // Discount: $100 (10% of $1000)
            // Total: $1000 + $50 - $100 = $950.00
            assertEquals(new BigDecimal("950.00"), result);
        }

        @Test
        @DisplayName("Should apply 15% discount for quantity >= 20")
        void shouldApply15PercentDiscountForQuantity20() {
            // Given: 25 x $100 with 5% tax, 15% discount
            order.setOrderAmount(25);

            BigDecimal result = calculator.calculate(order, product, category);

            // Base: $2500
            // Tax: $125
            // Discount: $375 (15% of $2500)
            // Total: $2500 + $125 - $375 = $2250.00
            assertEquals(new BigDecimal("2250.00"), result);
        }

        @Test
        @DisplayName("Should include discount rate in breakdown")
        void shouldIncludeDiscountRateInBreakdown() {
            order.setOrderAmount(10);
            PriceBreakdown breakdown = calculator.getBreakdown(order, product, category);

            assertEquals(new BigDecimal("0.10"), breakdown.getDiscountRate());
            assertEquals(new BigDecimal("100.00"), breakdown.getDiscountAmount());
        }
    }

    @Nested
    @DisplayName("Input Validation Tests")
    class ValidationTests {

        private DefaultPriceCalculator calculator;

        @BeforeEach
        void setUp() {
            calculator = new DefaultPriceCalculator();
        }

        @Test
        @DisplayName("Should throw exception for null order")
        void shouldThrowExceptionForNullOrder() {
            assertThrows(IllegalArgumentException.class, () ->
                    calculator.calculate(null, product, category));
        }

        @Test
        @DisplayName("Should throw exception for null product")
        void shouldThrowExceptionForNullProduct() {
            assertThrows(IllegalArgumentException.class, () ->
                    calculator.calculate(order, null, category));
        }

        @Test
        @DisplayName("Should throw exception for null category")
        void shouldThrowExceptionForNullCategory() {
            assertThrows(IllegalArgumentException.class, () ->
                    calculator.calculate(order, product, null));
        }

        @Test
        @DisplayName("Should throw exception for zero order amount")
        void shouldThrowExceptionForZeroOrderAmount() {
            order.setOrderAmount(0);
            assertThrows(IllegalArgumentException.class, () ->
                    calculator.calculate(order, product, category));
        }

        @Test
        @DisplayName("Should throw exception for negative order amount")
        void shouldThrowExceptionForNegativeOrderAmount() {
            order.setOrderAmount(-1);
            assertThrows(IllegalArgumentException.class, () ->
                    calculator.calculate(order, product, category));
        }
    }
}
