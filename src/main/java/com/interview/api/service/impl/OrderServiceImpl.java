package com.interview.api.service.impl;

import com.interview.api.calculator.dto.PriceBreakdown;
import com.interview.api.calculator.service.PriceCalculationService;
import com.interview.api.dto.request.CreateOrderRequest;
import com.interview.api.dto.request.UpdateOrderRequest;
import com.interview.api.dto.response.OrderResponse;
import com.interview.api.dto.response.UserOrdersResponse;
import com.interview.api.entity.Order;
import com.interview.api.entity.Product;
import com.interview.api.entity.User;
import com.interview.api.exception.ResourceNotFoundException;
import com.interview.api.repository.OrderRepository;
import com.interview.api.repository.ProductRepository;
import com.interview.api.repository.UserRepository;
import com.interview.api.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Order Service Implementation
 * Handles business logic for Order operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PriceCalculationService priceCalculationService;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.debug("Creating order for user: {}, product: {}, amount: {}",
                request.getUserId(), request.getProductId(), request.getOrderAmount());

        // Validate and fetch user
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", request.getUserId());
                    return new ResourceNotFoundException("User", "userId", request.getUserId());
                });

        // Validate and fetch product with category
        Product product = productRepository.findByIdWithCategory(request.getProductId())
                .orElseThrow(() -> {
                    log.warn("Product not found with ID: {}", request.getProductId());
                    return new ResourceNotFoundException("Product", "productId", request.getProductId());
                });

        // Create order
        Order order = Order.builder()
                .user(user)
                .product(product)
                .orderAmount(request.getOrderAmount())
                .status(Order.OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.save(order);

        // Use Strategy Pattern calculator for pricing
        PriceBreakdown breakdown = priceCalculationService.getPriceBreakdown(savedOrder);

        log.info("Order created successfully with ID: {}, totalCost: {}, calculator: {}",
                savedOrder.getOrderId(), breakdown.getTotalCost(), breakdown.getCalculatorType());

        return OrderResponse.fromEntity(savedOrder, breakdown);
    }

    @Override
    @Transactional
    public OrderResponse updateOrder(Long orderId, UpdateOrderRequest request) {
        log.debug("Updating order with ID: {}", orderId);

        Order order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> {
                    log.warn("Order not found with ID: {}", orderId);
                    return new ResourceNotFoundException("Order", "orderId", orderId);
                });

        // Update order amount if provided
        if (request.getOrderAmount() != null) {
            log.debug("Updating order amount from {} to {}",
                    order.getOrderAmount(), request.getOrderAmount());
            order.setOrderAmount(request.getOrderAmount());
        }

        // Update product if provided
        if (request.getProductId() != null) {
            Product newProduct = productRepository.findByIdWithCategory(request.getProductId())
                    .orElseThrow(() -> {
                        log.warn("Product not found with ID: {}", request.getProductId());
                        return new ResourceNotFoundException("Product", "productId", request.getProductId());
                    });
            log.debug("Updating product from {} to {}",
                    order.getProduct().getProductId(), request.getProductId());
            order.setProduct(newProduct);
        }

        // Update status if provided
        if (request.getStatus() != null) {
            log.debug("Updating status from {} to {}",
                    order.getStatus(), request.getStatus());
            order.setStatus(request.getStatus());
        }

        Order updatedOrder = orderRepository.save(order);

        // Use Strategy Pattern calculator for pricing
        PriceBreakdown breakdown = priceCalculationService.getPriceBreakdown(updatedOrder);

        log.info("Order updated successfully with ID: {}, totalCost: {}",
                updatedOrder.getOrderId(), breakdown.getTotalCost());

        return OrderResponse.fromEntity(updatedOrder, breakdown);
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId) {
        log.debug("Deleting order with ID: {}", orderId);

        if (!orderRepository.existsById(orderId)) {
            log.warn("Order not found with ID: {}", orderId);
            throw new ResourceNotFoundException("Order", "orderId", orderId);
        }

        orderRepository.deleteById(orderId);

        log.info("Order deleted successfully with ID: {}", orderId);
    }

    @Override
    public UserOrdersResponse getOrdersByUserId(Long userId) {
        log.debug("Fetching orders for user ID: {}", userId);

        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User", "userId", userId);
                });

        // Fetch orders with product and category (eager loading to avoid N+1)
        List<Order> orders = orderRepository.findByUserIdWithProductAndCategory(userId);

        // Convert to response DTOs with Strategy Pattern pricing
        List<OrderResponse> orderResponses = orders.stream()
                .map(order -> {
                    PriceBreakdown breakdown = priceCalculationService.getPriceBreakdown(order);
                    return OrderResponse.fromEntity(order, breakdown);
                })
                .collect(Collectors.toList());

        // Build response with summary
        UserOrdersResponse response = UserOrdersResponse.builder()
                .userId(userId)
                .username(user.getUsername())
                .totalOrders(orderResponses.size())
                .totalAmount(UserOrdersResponse.calculateTotalAmount(orderResponses))
                .orders(orderResponses)
                .build();

        log.debug("Found {} orders for user {} with total amount: {}",
                response.getTotalOrders(), userId, response.getTotalAmount());

        return response;
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        log.debug("Fetching order with ID: {}", orderId);

        Order order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> {
                    log.warn("Order not found with ID: {}", orderId);
                    return new ResourceNotFoundException("Order", "orderId", orderId);
                });

        // Use Strategy Pattern calculator for pricing
        PriceBreakdown breakdown = priceCalculationService.getPriceBreakdown(order);

        return OrderResponse.fromEntity(order, breakdown);
    }
}
