package com.interview.api.controller;

import com.interview.api.dto.response.ApiResponse;
import com.interview.api.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * User REST Controller
 * Handles HTTP requests for User operations
 *
 * API Endpoints:
 * - DELETE /api/User/{userId} - Delete a user and all associated orders
 */
@Slf4j
@RestController
@RequestMapping("/api/User")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * DELETE /api/User/{userId}
     * Deletes a user and all their associated orders
     *
     * @param userId the user ID to delete
     * @return Success response
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable("userId") Long userId) {

        log.info("DELETE /api/User/{} - Deleting user and associated orders", userId);

        userService.deleteUser(userId);

        return ResponseEntity.ok(ApiResponse.success(
                String.format("User %d and all associated orders deleted successfully", userId)));
    }
}
