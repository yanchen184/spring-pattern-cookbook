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

        // Create Product Categories
        ProductCategory electronics = categoryRepository.save(ProductCategory.builder()
                .categoryName("Electronics")
                .taxRate(new BigDecimal("0.10"))  // 10% tax
                .build());

        ProductCategory clothing = categoryRepository.save(ProductCategory.builder()
                .categoryName("Clothing")
                .taxRate(new BigDecimal("0.05"))  // 5% tax
                .build());

        ProductCategory food = categoryRepository.save(ProductCategory.builder()
                .categoryName("Food & Beverages")
                .taxRate(new BigDecimal("0.02"))  // 2% tax
                .build());
        log.info("Created {} categories", 3);

        // Create Products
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

        Product coffee = productRepository.save(Product.builder()
                .productName("Premium Coffee Beans")
                .unitPrice(new BigDecimal("24.99"))
                .productCategory(food)
                .build());
        log.info("Created {} products", 5);

        // Create Orders
        orderRepository.save(Order.builder()
                .user(user1)
                .product(laptop)
                .orderAmount(1)
                .status(Order.OrderStatus.CONFIRMED)
                .build());

        orderRepository.save(Order.builder()
                .user(user1)
                .product(tshirt)
                .orderAmount(3)
                .status(Order.OrderStatus.SHIPPED)
                .build());

        orderRepository.save(Order.builder()
                .user(user2)
                .product(smartphone)
                .orderAmount(2)
                .status(Order.OrderStatus.PENDING)
                .build());

        orderRepository.save(Order.builder()
                .user(user2)
                .product(coffee)
                .orderAmount(5)
                .status(Order.OrderStatus.DELIVERED)
                .build());

        orderRepository.save(Order.builder()
                .user(user3)
                .product(jeans)
                .orderAmount(2)
                .status(Order.OrderStatus.PROCESSING)
                .build());
        log.info("Created {} orders", 5);

        log.info("Sample data initialization completed successfully!");
    }
}
