package com.interview.api.service.impl;

import com.interview.api.dto.response.ProductResponse;
import com.interview.api.entity.Product;
import com.interview.api.exception.ResourceNotFoundException;
import com.interview.api.repository.ProductRepository;
import com.interview.api.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Product Service Implementation
 * Handles business logic for Product operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public ProductResponse getProductById(Long productId) {
        log.debug("Fetching product with ID: {}", productId);

        Product product = productRepository.findByIdWithCategory(productId)
                .orElseThrow(() -> {
                    log.warn("Product not found with ID: {}", productId);
                    return new ResourceNotFoundException("Product", "productId", productId);
                });

        log.debug("Found product: {} with category: {}",
                product.getProductName(),
                product.getProductCategory().getCategoryName());

        return ProductResponse.fromEntity(product);
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        log.debug("Fetching all products");

        List<Product> products = productRepository.findAllWithCategory();

        log.debug("Found {} products", products.size());

        return products.stream()
                .map(ProductResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        log.debug("Fetching products for category ID: {}", categoryId);

        List<Product> products = productRepository.findByProductCategory_CategoryId(categoryId);

        log.debug("Found {} products in category {}", products.size(), categoryId);

        return products.stream()
                .map(ProductResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
