package com.interview.api.config;

import com.interview.api.entity.Order;
import com.interview.api.entity.Product;
import com.interview.api.entity.ProductCategory;
import com.interview.api.entity.User;
import com.interview.api.repository.OrderRepository;
import com.interview.api.repository.ProductCategoryRepository;
import com.interview.api.repository.ProductRepository;
import com.interview.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Data Initializer
 * Seeds the database with sample data for development and testing
 * Only runs when 'dev' profile is active
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductCategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Initializing sample data...");

        // Check if data already exists
        if (userRepository.count() > 0) {
            log.info("Data already exists, skipping initialization");
            return;
        }

        // Create Users
        User user1 = userRepository.save(User.builder().username("john_doe").email("john.doe@example.com").build());
        User user2 = userRepository.save(User.builder().username("jane_smith").email("jane.smith@example.com").build());
        User user3 = userRepository.save(User.builder().username("bob_wilson").email("bob.wilson@example.com").build());
        log.info("Created {} users", 3);

        // Create Product Categories (matching Strategy Pattern calculators)
        // ELECTRONICS - has eco-tax (2% additional)
        ProductCategory electronics = categoryRepository.save(ProductCategory.builder()
                .categoryName("Electronics")
                .taxRate(new BigDecimal("0.10"))  // 10% tax + 2% eco-tax
                .build());

        // FOOD - has capped tax rate (max 3%)
        ProductCategory food = categoryRepository.save(ProductCategory.builder()
                .categoryName("Food")
                .taxRate(new BigDecimal("0.05"))  // Will be capped to 3%
                .build());

        // LUXURY - has luxury surcharge (10% on items > $1000)
        ProductCategory luxury = categoryRepository.save(ProductCategory.builder()
                .categoryName("Luxury")
                .taxRate(new BigDecimal("0.08"))  // 8% tax + 10% luxury tax
                .build());

        // PROMOTIONAL - has quantity discounts (5%/10%/15%)
        ProductCategory promotional = categoryRepository.save(ProductCategory.builder()
                .categoryName("Promotional")
                .taxRate(new BigDecimal("0.05"))  // 5% tax with potential discounts
                .build());

        // Standard category (uses default calculator)
        ProductCategory clothing = categoryRepository.save(ProductCategory.builder()
                .categoryName("Clothing")
                .taxRate(new BigDecimal("0.05"))  // 5% tax
                .build());

        log.info("Created {} categories (Electronics, Food, Luxury, Promotional, Clothing)", 5);

        // Create Products for each category to test different calculators

        // ELECTRONICS products (with eco-tax)
        Product laptop = productRepository.save(Product.builder()
                .productName("Laptop Pro 15")
                .unitPrice(new BigDecimal("1299.99"))
                .productCategory(electronics)
                .build());

        Product smartphone = productRepository.save(Product.builder()
                .productName("Smartphone X")
                .unitPrice(new BigDecimal("899.99"))
                .productCategory(electronics)
                .build());

        // FOOD products (with capped tax rate)
        Product coffee = productRepository.save(Product.builder()
                .productName("Premium Coffee Beans")
                .unitPrice(new BigDecimal("24.99"))
                .productCategory(food)
                .build());

        Product organicMilk = productRepository.save(Product.builder()
                .productName("Organic Milk 1L")
                .unitPrice(new BigDecimal("5.99"))
                .productCategory(food)
                .build());

        // LUXURY products (with luxury tax for items > $1000)
        Product diamondRing = productRepository.save(Product.builder()
                .productName("Diamond Ring")
                .unitPrice(new BigDecimal("2500.00"))
                .productCategory(luxury)
                .build());

        Product designerWatch = productRepository.save(Product.builder()
                .productName("Designer Watch")
                .unitPrice(new BigDecimal("500.00"))  // Below $1000 threshold
                .productCategory(luxury)
                .build());

        // PROMOTIONAL products (with quantity discounts)
        Product promoTshirt = productRepository.save(Product.builder()
                .productName("Promo T-Shirt")
                .unitPrice(new BigDecimal("19.99"))
                .productCategory(promotional)
                .build());

        Product promoMug = productRepository.save(Product.builder()
                .productName("Promo Coffee Mug")
                .unitPrice(new BigDecimal("9.99"))
                .productCategory(promotional)
                .build());

        // CLOTHING products (standard calculation)
        Product tshirt = productRepository.save(Product.builder()
                .productName("Cotton T-Shirt")
                .unitPrice(new BigDecimal("29.99"))
                .productCategory(clothing)
                .build());

        Product jeans = productRepository.save(Product.builder()
                .productName("Denim Jeans")
                .unitPrice(new BigDecimal("59.99"))
                .productCategory(clothing)
                .build());

        log.info("Created {} products across 5 categories", 10);

        // Create Orders to test each calculator type

        // Order 1: Electronics (eco-tax applies)
        orderRepository.save(Order.builder()
                .user(user1)
                .product(laptop)
                .orderAmount(1)
                .status(Order.OrderStatus.CONFIRMED)
                .build());

        // Order 2: Clothing (default calculator)
        orderRepository.save(Order.builder()
                .user(user1)
                .product(tshirt)
                .orderAmount(3)
                .status(Order.OrderStatus.SHIPPED)
                .build());

        // Order 3: Electronics (eco-tax applies)
        orderRepository.save(Order.builder()
                .user(user2)
                .product(smartphone)
                .orderAmount(2)
                .status(Order.OrderStatus.PENDING)
                .build());

        // Order 4: Food (capped tax rate at 3%)
        orderRepository.save(Order.builder()
                .user(user2)
                .product(coffee)
                .orderAmount(5)
                .status(Order.OrderStatus.DELIVERED)
                .build());

        // Order 5: Clothing (default calculator)
        orderRepository.save(Order.builder()
                .user(user3)
                .product(jeans)
                .orderAmount(2)
                .status(Order.OrderStatus.PROCESSING)
                .build());

        // Order 6: Luxury (luxury tax applies, > $1000)
        orderRepository.save(Order.builder()
                .user(user1)
                .product(diamondRing)
                .orderAmount(1)
                .status(Order.OrderStatus.CONFIRMED)
                .build());

        // Order 7: Luxury (no luxury tax, < $1000)
        orderRepository.save(Order.builder()
                .user(user2)
                .product(designerWatch)
                .orderAmount(1)
                .status(Order.OrderStatus.PENDING)
                .build());

        // Order 8: Promotional (no discount, qty < 5)
        orderRepository.save(Order.builder()
                .user(user3)
                .product(promoTshirt)
                .orderAmount(3)
                .status(Order.OrderStatus.CONFIRMED)
                .build());

        // Order 9: Promotional (5% discount, qty = 5)
        orderRepository.save(Order.builder()
                .user(user1)
                .product(promoMug)
                .orderAmount(5)
                .status(Order.OrderStatus.SHIPPED)
                .build());

        // Order 10: Promotional (15% discount, qty = 25)
        orderRepository.save(Order.builder()
                .user(user2)
                .product(promoTshirt)
                .orderAmount(25)
                .status(Order.OrderStatus.DELIVERED)
                .build());

        log.info("Created {} orders to test all calculator types", 10);

        log.info("=== Sample Data Initialization Summary ===");
        log.info("  Users: 3");
        log.info("  Categories: 5 (Electronics, Food, Luxury, Promotional, Clothing)");
        log.info("  Products: 10");
        log.info("  Orders: 10");
        log.info("  Calculator types tested: Electronics(eco-tax), Food(capped-tax), Luxury(surcharge), Promotional(discount), Default");
        log.info("==========================================");
    }
}
