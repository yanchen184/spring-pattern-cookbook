package com.interview.api.repository;

import com.interview.api.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ProductCategory Repository
 * Provides data access operations for ProductCategory entity
 */
@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {

    /**
     * Find category by name
     */
    Optional<ProductCategory> findByCategoryName(String categoryName);

    /**
     * Check if category name already exists
     */
    boolean existsByCategoryName(String categoryName);
}
