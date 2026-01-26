package com.interview.api.service;

import com.interview.api.entity.User;

/**
 * User Service Interface
 * Defines business operations for User entity
 */
public interface UserService {

    /**
     * Delete a user and all associated orders
     * This operation cascades deletion to all user's orders
     *
     * @param userId the user ID to delete
     */
    void deleteUser(Long userId);

    /**
     * Get user by ID
     *
     * @param userId the user ID
     * @return User entity
     */
    User getUserById(Long userId);

    /**
     * Check if user exists
     *
     * @param userId the user ID
     * @return true if user exists
     */
    boolean existsById(Long userId);
}
