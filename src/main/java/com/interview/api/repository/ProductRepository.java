package com.interview.api.repository;

import com.interview.api.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Product Repository
 * Provides data access operations for Product entity
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find product with category eagerly loaded (avoid N+1 problem)
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.productCategory WHERE p.productId = :productId")
    Optional<Product> findByIdWithCategory(@Param("productId") Long productId);

    /**
     * Find all products by category ID
     */
    List<Product> findByProductCategory_CategoryId(Long categoryId);

    /**
     * Find all products with categories eagerly loaded
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.productCategory")
    List<Product> findAllWithCategory();

    /**
     * Find products by name containing (case-insensitive search)
     */
    List<Product> findByProductNameContainingIgnoreCase(String productName);
}
