package com.interview.api.service.impl;

import com.interview.api.entity.User;
import com.interview.api.exception.ResourceNotFoundException;
import com.interview.api.repository.OrderRepository;
import com.interview.api.repository.UserRepository;
import com.interview.api.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * User Service Implementation
 * Handles business logic for User operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        log.debug("Deleting user with ID: {} and all associated orders", userId);

        // Validate user exists
        if (!userRepository.existsById(userId)) {
            log.warn("User not found with ID: {}", userId);
            throw new ResourceNotFoundException("User", "userId", userId);
        }

        // Count orders before deletion for logging
        long orderCount = orderRepository.countByUser_UserId(userId);

        // Delete all orders for this user first
        // This is more efficient than relying on cascade for large datasets
        orderRepository.deleteByUserId(userId);
        log.debug("Deleted {} orders for user ID: {}", orderCount, userId);

        // Delete the user
        userRepository.deleteById(userId);

        log.info("User deleted successfully with ID: {}, along with {} orders", userId, orderCount);
    }

    @Override
    public User getUserById(Long userId) {
        log.debug("Fetching user with ID: {}", userId);

        return userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User", "userId", userId);
                });
    }

    @Override
    public boolean existsById(Long userId) {
        return userRepository.existsById(userId);
    }
}
