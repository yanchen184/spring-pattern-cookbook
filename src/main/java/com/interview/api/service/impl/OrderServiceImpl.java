package com.interview.api.service.impl;

import com.interview.api.dto.request.CreateOrderRequest;
import com.interview.api.dto.request.UpdateOrderRequest;
import com.interview.api.dto.response.OrderResponse;
import com.interview.api.dto.response.UserOrdersResponse;
import com.interview.api.entity.Order;
import com.interview.api.entity.Product;
import com.interview.api.entity.User;
import com.interview.api.exception.types.ResourceNotFoundException;
import com.interview.api.notification.event.OrderCancelledEvent;
import com.interview.api.notification.event.OrderCreatedEvent;
import com.interview.api.notification.event.OrderShippedEvent;
import com.interview.api.repository.OrderRepository;
import com.interview.api.repository.ProductRepository;
import com.interview.api.repository.UserRepository;
import com.interview.api.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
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
    private final ApplicationEventPublisher eventPublisher;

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

        log.info("Order created successfully with ID: {}, totalCost: {}",
                savedOrder.getOrderId(), savedOrder.calculateTotalCost());

        publishOrderCreatedEvent(savedOrder);

        return OrderResponse.fromEntity(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponse updateOrder(Long orderId, UpdateOrderRequest request) {
        log.debug("Updating order with ID: {}", orderId);

        Order.OrderStatus previousStatus = null;
        Order order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> {
                    log.warn("Order not found with ID: {}", orderId);
                    return new ResourceNotFoundException("Order", "orderId", orderId);
                });

        previousStatus = order.getStatus();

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

        log.info("Order updated successfully with ID: {}", updatedOrder.getOrderId());

        publishStatusChangeEvents(updatedOrder, previousStatus, request.getStatus());

        return OrderResponse.fromEntity(updatedOrder);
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

        // Convert to response DTOs
        List<OrderResponse> orderResponses = orders.stream()
                .map(OrderResponse::fromEntity)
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

        

        return OrderResponse.fromEntity(order);
    }

    private void publishOrderCreatedEvent(Order order) {
        log.debug("Publishing OrderCreatedEvent for Order ID: {}", order.getOrderId());
        eventPublisher.publishEvent(new OrderCreatedEvent(this, order));
    }

    private void publishStatusChangeEvents(Order order, Order.OrderStatus previousStatus, Order.OrderStatus newStatus) {
        if (newStatus == null || newStatus == previousStatus) {
            return;
        }
        switch (newStatus) {
            case SHIPPED -> {
                log.debug("Publishing OrderShippedEvent for Order ID: {}", order.getOrderId());
                eventPublisher.publishEvent(new OrderShippedEvent(this, order));
            }
            case CANCELLED -> {
                log.debug("Publishing OrderCancelledEvent for Order ID: {}", order.getOrderId());
                eventPublisher.publishEvent(new OrderCancelledEvent(this, order));
            }
            default -> log.debug("No notification event for status change to: {}", newStatus);
        }
    }
}
