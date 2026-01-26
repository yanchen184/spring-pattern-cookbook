package com.interview.api.repository;

import com.interview.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User Repository
 * Provides data access operations for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);

    /**
     * Check if username already exists
     */
    boolean existsByUsername(String username);

    /**
     * Find user with orders eagerly loaded
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.orders WHERE u.userId = :userId")
    Optional<User> findByIdWithOrders(@Param("userId") Long userId);
}
