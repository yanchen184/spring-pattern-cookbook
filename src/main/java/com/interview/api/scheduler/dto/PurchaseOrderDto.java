package com.interview.api.scheduler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for individual purchase order data in export batches.
 * Contains all relevant order information for analytics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderDto {

    /**
     * Unique order identifier
     */
    private Long orderId;

    /**
     * User identifier who placed the order
     */
    private Long userId;

    /**
     * Username of the customer
     */
    private String username;

    /**
     * Product identifier
     */
    private Long productId;

    /**
     * Name of the ordered product
     */
    private String productName;

    /**
     * Product category name
     */
    private String categoryName;

    /**
     * Quantity ordered
     */
    private Integer orderAmount;

    /**
     * Unit price at time of order
     */
    private BigDecimal unitPrice;

    /**
     * Tax rate applied to the order
     */
    private BigDecimal taxRate;

    /**
     * Total cost including tax
     */
    private BigDecimal totalCost;

    /**
     * Order status
     */
    private String orderStatus;

    /**
     * Timestamp when the order was created
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime orderTime;
}
