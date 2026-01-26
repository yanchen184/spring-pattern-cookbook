package com.interview.api.controller;

import com.interview.api.dto.request.CreateOrderRequest;
import com.interview.api.dto.request.UpdateOrderRequest;
import com.interview.api.dto.response.ApiResponse;
import com.interview.api.dto.response.OrderResponse;
import com.interview.api.dto.response.UserOrdersResponse;
import com.interview.api.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Order REST Controller
 * Handles HTTP requests for Order operations
 *
 * API Endpoints:
 * - POST /api/Order - Create a new order
 * - PATCH /api/Order/{order_id} - Update an existing order
 * - DELETE /api/Order/{order_id} - Delete an order
 * - GET /api/Order/{userId} - Get all orders for a user with totalCost calculation
 */
@Slf4j
@RestController
@RequestMapping("/api/Order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/Order
     * Creates a new order
     *
     * @param request the order creation request
     * @return OrderResponse with created order details
     */
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        log.info("POST /api/Order - Creating order for user: {}, product: {}",
                request.getUserId(), request.getProductId());

        OrderResponse order = orderService.createOrder(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created successfully", order));
    }

    /**
     * PATCH /api/Order/{order_id}
     * Updates an existing order (partial update)
     *
     * @param orderId the order ID to update
     * @param request the update request with optional fields
     * @return OrderResponse with updated order details
     */
    @PatchMapping("/{order_id}")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrder(
            @PathVariable("order_id") Long orderId,
            @Valid @RequestBody UpdateOrderRequest request) {

        log.info("PATCH /api/Order/{} - Updating order", orderId);

        OrderResponse order = orderService.updateOrder(orderId, request);

        return ResponseEntity.ok(ApiResponse.success("Order updated successfully", order));
    }

    /**
     * DELETE /api/Order/{order_id}
     * Deletes an order
     *
     * @param orderId the order ID to delete
     * @return Success response
     */
    @DeleteMapping("/{order_id}")
    public ResponseEntity<ApiResponse<Void>> deleteOrder(
            @PathVariable("order_id") Long orderId) {

        log.info("DELETE /api/Order/{} - Deleting order", orderId);

        orderService.deleteOrder(orderId);

        return ResponseEntity.ok(ApiResponse.success("Order deleted successfully"));
    }

    /**
     * GET /api/Order/{userId}
     * Retrieves all orders for a specific user with total cost calculation
     * totalCost = order_amount x unit_price x (1 + tax_rate)
     *
     * @param userId the user ID
     * @return UserOrdersResponse with all orders and calculated totals
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserOrdersResponse>> getOrdersByUserId(
            @PathVariable("userId") Long userId) {

        log.info("GET /api/Order/{} - Fetching orders for user", userId);

        UserOrdersResponse userOrders = orderService.getOrdersByUserId(userId);

        return ResponseEntity.ok(ApiResponse.success(
                String.format("Retrieved %d orders for user %d",
                        userOrders.getTotalOrders(), userId),
                userOrders));
    }
}
