package com.interview.api.exception.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.interview.api.exception.code.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Error Response
 * Standardized error response format for all API errors.
 *
 * <p>This class provides a consistent structure for error responses across the API,
 * including error code, message, details, timestamp, and optional path and trace ID.</p>
 *
 * <p>JSON output example:</p>
 * <pre>
 * {
 *   "code": "E1001",
 *   "message": "User not found",
 *   "details": {
 *     "userId": 123
 *   },
 *   "timestamp": "2026-01-26T10:30:00",
 *   "path": "/api/users/123",
 *   "traceId": "abc123"
 * }
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * Error code (e.g., "E1001", "E2001")
     */
    private String code;

    /**
     * Human-readable error message
     */
    private String message;

    /**
     * Additional error details (field errors, resource IDs, etc.)
     */
    private Map<String, Object> details;

    /**
     * Timestamp when the error occurred
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * Request path that caused the error
     */
    private String path;

    /**
     * Trace ID for distributed tracing (optional)
     */
    private String traceId;

    // ==================== Factory Methods ====================

    /**
     * Create error response from ErrorCode
     *
     * @param errorCode the error code enum
     * @return ErrorResponse instance
     */
    public static ErrorResponse fromErrorCode(ErrorCode errorCode) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getDefaultMessage())
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create error response from ErrorCode with custom message
     *
     * @param errorCode the error code enum
     * @param message custom message
     * @return ErrorResponse instance
     */
    public static ErrorResponse fromErrorCode(ErrorCode errorCode, String message) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create error response from ErrorCode with details
     *
     * @param errorCode the error code enum
     * @param details additional details
     * @return ErrorResponse instance
     */
    public static ErrorResponse fromErrorCode(ErrorCode errorCode, Map<String, Object> details) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getDefaultMessage())
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create error response from ErrorCode with message and details
     *
     * @param errorCode the error code enum
     * @param message custom message
     * @param details additional details
     * @return ErrorResponse instance
     */
    public static ErrorResponse fromErrorCode(ErrorCode errorCode, String message, Map<String, Object> details) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(message)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create error response for validation errors with field errors
     *
     * @param fieldErrors list of field errors
     * @return ErrorResponse instance
     */
    public static ErrorResponse validationError(List<FieldError> fieldErrors) {
        return ErrorResponse.builder()
                .code(ErrorCode.INVALID_INPUT.getCode())
                .message(String.format("Validation failed for %d field(s)", fieldErrors.size()))
                .details(Map.of("fields", fieldErrors))
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create error response for validation errors with custom message
     *
     * @param message custom message
     * @param fieldErrors list of field errors
     * @return ErrorResponse instance
     */
    public static ErrorResponse validationError(String message, List<FieldError> fieldErrors) {
        return ErrorResponse.builder()
                .code(ErrorCode.INVALID_INPUT.getCode())
                .message(message)
                .details(Map.of("fields", fieldErrors))
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create error response for internal server error
     *
     * @return ErrorResponse instance
     */
    public static ErrorResponse internalError() {
        return ErrorResponse.builder()
                .code(ErrorCode.INTERNAL_ERROR.getCode())
                .message("An unexpected error occurred. Please try again later.")
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create error response for internal server error with trace ID
     *
     * @param traceId the trace ID for debugging
     * @return ErrorResponse instance
     */
    public static ErrorResponse internalError(String traceId) {
        return ErrorResponse.builder()
                .code(ErrorCode.INTERNAL_ERROR.getCode())
                .message("An unexpected error occurred. Please try again later.")
                .timestamp(LocalDateTime.now())
                .traceId(traceId)
                .build();
    }

    // ==================== Builder Helper Methods ====================

    /**
     * Add path to this response
     *
     * @param path the request path
     * @return this ErrorResponse with path set
     */
    public ErrorResponse withPath(String path) {
        this.path = path;
        return this;
    }

    /**
     * Add trace ID to this response
     *
     * @param traceId the trace ID
     * @return this ErrorResponse with traceId set
     */
    public ErrorResponse withTraceId(String traceId) {
        this.traceId = traceId;
        return this;
    }
}
