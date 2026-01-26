package com.interview.api.dto.request;

import com.interview.api.entity.Order.OrderStatus;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating an existing order
 * All fields are optional for PATCH operation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateOrderRequest {

    @Min(value = 1, message = "Order amount must be at least 1")
    private Integer orderAmount;

    private Long productId;

    private OrderStatus status;
}
