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

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final PriceCalculationService priceCalculationService;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.debug("Creating order for user: {}, product: {}, amount: {}",
                request.getUserId(), request.getProductId(), request.getOrderAmount());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", request.getUserId());
                    return ResourceNotFoundException.user(request.getUserId());
                });

        Product product = productRepository.findByIdWithCategory(request.getProductId())
                .orElseThrow(() -> {
                    log.warn("Product not found with ID: {}", request.getProductId());
                    return ResourceNotFoundException.product(request.getProductId());
                });

        Order order = Order.builder()
                .user(user)
                .product(product)
                .orderAmount(request.getOrderAmount())
                .status(Order.OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.save(order);
        PriceBreakdown breakdown = priceCalculationService.getPriceBreakdown(savedOrder);

        log.info("Order created successfully with ID: {}, totalCost: {}, calculator: {}",
                savedOrder.getOrderId(), breakdown.getTotalCost(), breakdown.getCalculatorType());

        publishOrderCreatedEvent(savedOrder);

        return OrderResponse.fromEntity(savedOrder, breakdown);
    }

    @Override
    @Transactional
    public OrderResponse updateOrder(Long orderId, UpdateOrderRequest request) {
        log.debug("Updating order with ID: {}", orderId);

        Order order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> {
                    log.warn("Order not found with ID: {}", orderId);
                    return ResourceNotFoundException.order(orderId);
                });

        Order.OrderStatus previousStatus = order.getStatus();

        if (request.getOrderAmount() \!= null) {
            order.setOrderAmount(request.getOrderAmount());
        }

        if (request.getProductId() \!= null) {
            Product newProduct = productRepository.findByIdWithCategory(request.getProductId())
                    .orElseThrow(() -> ResourceNotFoundException.product(request.getProductId()));
            order.setProduct(newProduct);
        }

        if (request.getStatus() \!= null) {
            order.setStatus(request.getStatus());
        }

        Order updatedOrder = orderRepository.save(order);
        PriceBreakdown breakdown = priceCalculationService.getPriceBreakdown(updatedOrder);

        publishStatusChangeEvents(updatedOrder, previousStatus, request.getStatus());

        return OrderResponse.fromEntity(updatedOrder, breakdown);
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId) {
        if (\!orderRepository.existsById(orderId)) {
            throw ResourceNotFoundException.order(orderId);
        }
        orderRepository.deleteById(orderId);
    }

    @Override
    public UserOrdersResponse getOrdersByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.user(userId));

        List<Order> orders = orderRepository.findByUserIdWithProductAndCategory(userId);

        List<OrderResponse> orderResponses = orders.stream()
                .map(order -> {
                    PriceBreakdown breakdown = priceCalculationService.getPriceBreakdown(order);
                    return OrderResponse.fromEntity(order, breakdown);
                })
                .collect(Collectors.toList());

        return UserOrdersResponse.builder()
                .userId(userId)
                .username(user.getUsername())
                .totalOrders(orderResponses.size())
                .totalAmount(UserOrdersResponse.calculateTotalAmount(orderResponses))
                .orders(orderResponses)
                .build();
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> ResourceNotFoundException.order(orderId));

        PriceBreakdown breakdown = priceCalculationService.getPriceBreakdown(order);
        return OrderResponse.fromEntity(order, breakdown);
    }

    private void publishOrderCreatedEvent(Order order) {
        eventPublisher.publishEvent(new OrderCreatedEvent(this, order));
    }

    private void publishStatusChangeEvents(Order order, Order.OrderStatus previousStatus, Order.OrderStatus newStatus) {
        if (newStatus == null || newStatus == previousStatus) {
            return;
        }
        switch (newStatus) {
            case SHIPPED -> eventPublisher.publishEvent(new OrderShippedEvent(this, order));
            case CANCELLED -> eventPublisher.publishEvent(new OrderCancelledEvent(this, order));
            default -> { }
        }
    }
}
