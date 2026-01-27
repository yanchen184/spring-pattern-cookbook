package com.interview.api.controller;

import com.interview.api.dto.response.ApiResponse;
import com.interview.api.logging.annotation.Loggable;
import com.interview.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * User REST Controller
 * Handles HTTP requests for User operations
 * <p>
 * API Endpoints:
 * - DELETE /api/User/{userId} - Delete a user and all associated orders
 */
@RestController
@RequestMapping("/api/User")
@RequiredArgsConstructor
@Loggable
public class UserController
{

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
			@PathVariable("userId") Long userId)
	{

		userService.deleteUser(userId);

		return ResponseEntity.ok(ApiResponse.success(
				String.format("User %d and all associated orders deleted successfully", userId)));
	}
}
