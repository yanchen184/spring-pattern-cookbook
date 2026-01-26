package com.interview.api.exception.base;

import com.interview.api.exception.code.ErrorCode;
import com.interview.api.exception.response.ErrorResponse;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

/**
 * Base API Exception
 * Abstract base class for all custom API exceptions.
 * Provides standardized error handling with error codes, messages, and additional details.
 *
 * <p>All custom exceptions should extend this class to ensure consistent error response format.</p>
 *
 * <p>Usage example:</p>
 * <pre>
 * throw new ResourceNotFoundException(ErrorCode.USER_NOT_FOUND, Map.of("userId", userId));
 * </pre>
 */
@Getter
public abstract class BaseApiException extends RuntimeException {

    /**
     * Error code enum containing code, default message, and HTTP status
     */
    private final ErrorCode errorCode;

    /**
     * Additional details about the error (e.g., field values, resource IDs)
     */
    private final Map<String, Object> details;

    /**
     * Timestamp when the exception was created
     */
    private final LocalDateTime timestamp;

    /**
     * Construct exception with error code only
     *
     * @param errorCode the error code enum
     */
    protected BaseApiException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.details = Collections.emptyMap();
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Construct exception with error code and custom message
     *
     * @param errorCode the error code enum
     * @param message custom error message
     */
    protected BaseApiException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.details = Collections.emptyMap();
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Construct exception with error code and additional details
     *
     * @param errorCode the error code enum
     * @param details additional error details
     */
    protected BaseApiException(ErrorCode errorCode, Map<String, Object> details) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.details = details != null ? Map.copyOf(details) : Collections.emptyMap();
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Construct exception with error code, custom message, and additional details
     *
     * @param errorCode the error code enum
     * @param message custom error message
     * @param details additional error details
     */
    protected BaseApiException(ErrorCode errorCode, String message, Map<String, Object> details) {
        super(message);
        this.errorCode = errorCode;
        this.details = details != null ? Map.copyOf(details) : Collections.emptyMap();
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Construct exception with error code, custom message, details, and cause
     *
     * @param errorCode the error code enum
     * @param message custom error message
     * @param details additional error details
     * @param cause the underlying cause
     */
    protected BaseApiException(ErrorCode errorCode, String message, Map<String, Object> details, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.details = details != null ? Map.copyOf(details) : Collections.emptyMap();
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Get the HTTP status associated with this exception
     *
     * @return HTTP status from the error code
     */
    public HttpStatus getHttpStatus() {
        return errorCode.getHttpStatus();
    }

    /**
     * Get the HTTP status code as integer
     *
     * @return HTTP status code
     */
    public int getStatusCode() {
        return errorCode.getStatusCode();
    }

    /**
     * Get the error code string
     *
     * @return error code string (e.g., "E1001")
     */
    public String getCode() {
        return errorCode.getCode();
    }

    /**
     * Convert this exception to an ErrorResponse object
     *
     * @return ErrorResponse representation of this exception
     */
    public ErrorResponse toErrorResponse() {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(getMessage())
                .details(details.isEmpty() ? null : details)
                .timestamp(timestamp)
                .build();
    }

    /**
     * Convert this exception to an ErrorResponse object with path information
     *
     * @param path the request path
     * @return ErrorResponse representation of this exception with path
     */
    public ErrorResponse toErrorResponse(String path) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(getMessage())
                .details(details.isEmpty() ? null : details)
                .timestamp(timestamp)
                .path(path)
                .build();
    }

    /**
     * Convert this exception to an ErrorResponse object with path and trace ID
     *
     * @param path the request path
     * @param traceId the trace ID for distributed tracing
     * @return ErrorResponse representation of this exception with path and trace ID
     */
    public ErrorResponse toErrorResponse(String path, String traceId) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(getMessage())
                .details(details.isEmpty() ? null : details)
                .timestamp(timestamp)
                .path(path)
                .traceId(traceId)
                .build();
    }

    @Override
    public String toString() {
        return String.format("%s [code=%s, message=%s, details=%s]",
                getClass().getSimpleName(),
                errorCode.getCode(),
                getMessage(),
                details);
    }
}
