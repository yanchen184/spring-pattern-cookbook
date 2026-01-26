package com.interview.api.repository;

import com.interview.api.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Order Repository
 * Provides data access operations for Order entity
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find all orders by user ID with product and category eagerly loaded
     * This avoids N+1 query problem when calculating total costs
     */
    @Query("SELECT o FROM Order o " +
           "JOIN FETCH o.product p " +
           "JOIN FETCH p.productCategory " +
           "WHERE o.user.userId = :userId")
    List<Order> findByUserIdWithProductAndCategory(@Param("userId") Long userId);

    /**
     * Find order by ID with all related entities eagerly loaded
     */
    @Query("SELECT o FROM Order o " +
           "JOIN FETCH o.user " +
           "JOIN FETCH o.product p " +
           "JOIN FETCH p.productCategory " +
           "WHERE o.orderId = :orderId")
    Optional<Order> findByIdWithDetails(@Param("orderId") Long orderId);

    /**
     * Delete all orders by user ID
     */
    @Modifying
    @Query("DELETE FROM Order o WHERE o.user.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    /**
     * Count orders by user ID
     */
    long countByUser_UserId(Long userId);

    /**
     * Find orders by status
     */
    List<Order> findByStatus(Order.OrderStatus status);

    /**
     * Find all orders with full details for export
     */
    @Query("SELECT o FROM Order o " +
           "JOIN FETCH o.user " +
           "JOIN FETCH o.product p " +
           "JOIN FETCH p.productCategory " +
           "ORDER BY o.createdAt DESC")
    List<Order> findAllWithDetails();
}
