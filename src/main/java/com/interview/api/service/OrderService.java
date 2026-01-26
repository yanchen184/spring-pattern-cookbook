package com.interview.api.service;

import com.interview.api.dto.request.CreateOrderRequest;
import com.interview.api.dto.request.UpdateOrderRequest;
import com.interview.api.dto.response.OrderResponse;
import com.interview.api.dto.response.UserOrdersResponse;

/**
 * Order Service Interface
 * Defines business operations for Order entity
 */
public interface OrderService {

    /**
     * Create a new order
     *
     * @param request the order creation request
     * @return OrderResponse with created order details
     */
    OrderResponse createOrder(CreateOrderRequest request);

    /**
     * Update an existing order (partial update)
     *
     * @param orderId the order ID to update
     * @param request the update request with optional fields
     * @return OrderResponse with updated order details
     */
    OrderResponse updateOrder(Long orderId, UpdateOrderRequest request);

    /**
     * Delete an order
     *
     * @param orderId the order ID to delete
     */
    void deleteOrder(Long orderId);

    /**
     * Get all orders for a specific user with total cost calculation
     * totalCost = order_amount x unit_price x (1 + tax_rate)
     *
     * @param userId the user ID
     * @return UserOrdersResponse with all orders and total amounts
     */
    UserOrdersResponse getOrdersByUserId(Long userId);

    /**
     * Get order by ID
     *
     * @param orderId the order ID
     * @return OrderResponse with order details
     */
    OrderResponse getOrderById(Long orderId);
}
