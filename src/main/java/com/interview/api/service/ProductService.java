package com.interview.api.service;

import com.interview.api.dto.response.ProductResponse;

import java.util.List;

/**
 * Product Service Interface
 * Defines business operations for Product entity
 */
public interface ProductService {

    /**
     * Get product by ID
     *
     * @param productId the product ID
     * @return ProductResponse with product details and category info
     */
    ProductResponse getProductById(Long productId);

    /**
     * Get all products
     *
     * @return list of all products
     */
    List<ProductResponse> getAllProducts();

    /**
     * Get products by category ID
     *
     * @param categoryId the category ID
     * @return list of products in the category
     */
    List<ProductResponse> getProductsByCategory(Long categoryId);
}
