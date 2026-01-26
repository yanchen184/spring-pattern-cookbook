package com.interview.api.dto.response;

import com.interview.api.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for Product entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private Long categoryId;
    private String categoryName;
    private BigDecimal taxRate;

    /**
     * Factory method to create ProductResponse from Product entity
     */
    public static ProductResponse fromEntity(Product product) {
        if (product == null) {
            return null;
        }

        return ProductResponse.builder()
                .productId(product.getProductId())
                .productName(product.getProductName())
                .unitPrice(product.getUnitPrice())
                .categoryId(product.getCategoryId())
                .categoryName(product.getProductCategory() != null
                        ? product.getProductCategory().getCategoryName()
                        : null)
                .taxRate(product.getTaxRate())
                .build();
    }
}
