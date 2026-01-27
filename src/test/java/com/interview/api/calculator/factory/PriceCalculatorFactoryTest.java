package com.interview.api.calculator.factory;

import com.interview.api.calculator.strategy.PriceCalculator;
import com.interview.api.calculator.strategy.impl.DefaultPriceCalculator;
import com.interview.api.calculator.strategy.impl.ElectronicsPriceCalculator;
import com.interview.api.calculator.strategy.impl.FoodPriceCalculator;
import com.interview.api.calculator.strategy.impl.LuxuryPriceCalculator;
import com.interview.api.calculator.strategy.impl.PromotionalPriceCalculator;
import com.interview.api.entity.ProductCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Unit tests for PriceCalculatorFactory.
 * Tests factory's ability to auto-discover and select appropriate calculators.
 */
class PriceCalculatorFactoryTest
{

	private PriceCalculatorFactory factory;

	@BeforeEach
	void setUp()
	{
		// Create all calculator implementations
		List<PriceCalculator> calculators = List.of(
				new DefaultPriceCalculator(),
				new ElectronicsPriceCalculator(),
				new FoodPriceCalculator(),
				new LuxuryPriceCalculator(),
				new PromotionalPriceCalculator()
		);

		factory = new PriceCalculatorFactory(calculators);
	}

	@Test
	@DisplayName("Should return Electronics calculator for Electronics category")
	void shouldReturnElectronicsCalculator()
	{
		ProductCategory category = createCategory("Electronics");

		PriceCalculator calculator = factory.getCalculator(category);

		assertEquals("ELECTRONICS", calculator.getCategoryType());
		assertInstanceOf(ElectronicsPriceCalculator.class, calculator);
	}

	@Test
	@DisplayName("Should return Food calculator for Food category")
	void shouldReturnFoodCalculator()
	{
		ProductCategory category = createCategory("Food");

		PriceCalculator calculator = factory.getCalculator(category);

		assertEquals("FOOD", calculator.getCategoryType());
		assertInstanceOf(FoodPriceCalculator.class, calculator);
	}

	@Test
	@DisplayName("Should return Luxury calculator for Luxury category")
	void shouldReturnLuxuryCalculator()
	{
		ProductCategory category = createCategory("Luxury");

		PriceCalculator calculator = factory.getCalculator(category);

		assertEquals("LUXURY", calculator.getCategoryType());
		assertInstanceOf(LuxuryPriceCalculator.class, calculator);
	}

	@Test
	@DisplayName("Should return Promotional calculator for Promotional category")
	void shouldReturnPromotionalCalculator()
	{
		ProductCategory category = createCategory("Promotional");

		PriceCalculator calculator = factory.getCalculator(category);

		assertEquals("PROMOTIONAL", calculator.getCategoryType());
		assertInstanceOf(PromotionalPriceCalculator.class, calculator);
	}

	@Test
	@DisplayName("Should return Default calculator for unknown category")
	void shouldReturnDefaultCalculatorForUnknownCategory()
	{
		ProductCategory category = createCategory("UnknownCategory");

		PriceCalculator calculator = factory.getCalculator(category);

		assertEquals("DEFAULT", calculator.getCategoryType());
		assertInstanceOf(DefaultPriceCalculator.class, calculator);
	}

	@Test
	@DisplayName("Should return Default calculator for null category")
	void shouldReturnDefaultCalculatorForNullCategory()
	{
		PriceCalculator calculator = factory.getCalculator(null);

		assertEquals("DEFAULT", calculator.getCategoryType());
	}

	@Test
	@DisplayName("Should be case-insensitive for category matching")
	void shouldBeCaseInsensitiveForCategoryMatching()
	{
		ProductCategory category1 = createCategory("ELECTRONICS");
		ProductCategory category2 = createCategory("electronics");
		ProductCategory category3 = createCategory("Electronics");

		assertEquals("ELECTRONICS", factory.getCalculator(category1).getCategoryType());
		assertEquals("ELECTRONICS", factory.getCalculator(category2).getCategoryType());
		assertEquals("ELECTRONICS", factory.getCalculator(category3).getCategoryType());
	}

	@Test
	@DisplayName("Should cache calculator lookups")
	void shouldCacheCalculatorLookups()
	{
		ProductCategory category = createCategory("Electronics");

		PriceCalculator calculator1 = factory.getCalculator(category);
		PriceCalculator calculator2 = factory.getCalculator(category);

		// Should return same instance due to caching
		assertSame(calculator1, calculator2);
	}

	@Test
	@DisplayName("Should return all registered types")
	void shouldReturnAllRegisteredTypes()
	{
		List<String> types = factory.getRegisteredTypes();

		assertTrue(types.contains("DEFAULT"));
		assertTrue(types.contains("ELECTRONICS"));
		assertTrue(types.contains("FOOD"));
		assertTrue(types.contains("LUXURY"));
		assertTrue(types.contains("PROMOTIONAL"));
	}

	@Test
	@DisplayName("Should check if calculator exists for type")
	void shouldCheckIfCalculatorExistsForType()
	{
		assertTrue(factory.hasCalculatorFor("ELECTRONICS"));
		assertTrue(factory.hasCalculatorFor("electronics"));
		assertFalse(factory.hasCalculatorFor("NonExistent"));
		assertFalse(factory.hasCalculatorFor(null));
	}

	@Test
	@DisplayName("Should clear cache successfully")
	void shouldClearCacheSuccessfully()
	{
		ProductCategory category = createCategory("Electronics");

		// Populate cache
		PriceCalculator calculator1 = factory.getCalculator(category);

		// Clear cache
		factory.clearCache();

		// Get again - should still work
		PriceCalculator calculator2 = factory.getCalculator(category);

		assertNotNull(calculator2);
		assertEquals("ELECTRONICS", calculator2.getCategoryType());
	}

	private ProductCategory createCategory(String name)
	{
		return ProductCategory.builder()
				.categoryId(1L)
				.categoryName(name)
				.taxRate(new BigDecimal("0.10"))
				.build();
	}
}
