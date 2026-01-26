package com.interview.api.exception.handler;

import com.interview.api.exception.base.BaseApiException;
import com.interview.api.exception.code.ErrorCode;
import com.interview.api.exception.response.ErrorResponse;
import com.interview.api.exception.response.FieldError;
import com.interview.api.exception.types.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Global Exception Handler
 * Centralized exception handling for all REST controllers.
 *
 * <p>This handler provides consistent error response format across the entire API,
 * handling both custom exceptions (extending BaseApiException) and standard Spring/Java exceptions.</p>
 *
 * <p>Exception handling priority (from most specific to general):</p>
 * <ol>
 *   <li>Custom API exceptions (BaseApiException and subclasses)</li>
 *   <li>Rate limit exceptions</li>
 *   <li>Spring validation exceptions</li>
 *   <li>Spring web exceptions</li>
 *   <li>JPA/Database exceptions</li>
 *   <li>Generic exceptions (fallback)</li>
 * </ol>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ==================== Custom API Exceptions ====================

    /**
     * Handle all custom API exceptions extending BaseApiException
     */
    @ExceptionHandler(BaseApiException.class)
    public ResponseEntity<ErrorResponse> handleBaseApiException(
            BaseApiException ex,
            HttpServletRequest request) {

        logException(ex, request);

        ErrorResponse response = ex.toErrorResponse(request.getRequestURI());

        return ResponseEntity
                .status(ex.getHttpStatus())
                .body(response);
    }

    /**
     * Handle ValidationException separately for field-level error details
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            ValidationException ex,
            HttpServletRequest request) {

        logException(ex, request);

        ErrorResponse response = ex.toErrorResponse(request.getRequestURI());

        return ResponseEntity
                .status(ex.getHttpStatus())
                .body(response);
    }

    // ==================== Spring Validation Exceptions ====================

    /**
     * Handle validation errors from @Valid annotations
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        log.warn("Validation failed - Path: {}", request.getRequestURI());

        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> {
                    log.debug("Validation error - Field: {}, Message: {}, RejectedValue: {}",
                            error.getField(), error.getDefaultMessage(), error.getRejectedValue());
                    return FieldError.fromSpring(error);
                })
                .collect(Collectors.toList());

        ErrorResponse response = ErrorResponse.builder()
                .code(ErrorCode.INVALID_INPUT.getCode())
                .message(String.format("Validation failed for %d field(s)", fieldErrors.size()))
                .details(Map.of("fields", fieldErrors))
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    /**
     * Handle constraint violations from @Validated on path variables and request parameters
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        log.warn("Constraint violation - Path: {}", request.getRequestURI());

        List<FieldError> fieldErrors = ex.getConstraintViolations().stream()
                .map(this::toFieldError)
                .collect(Collectors.toList());

        ErrorResponse response = ErrorResponse.builder()
                .code(ErrorCode.INVALID_INPUT.getCode())
                .message("Constraint violation")
                .details(Map.of("fields", fieldErrors))
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // ==================== Spring Web Exceptions ====================

    /**
     * Handle type mismatch errors (e.g., invalid path variable type)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatchException(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        String expectedType = ex.getRequiredType() != null
                ? ex.getRequiredType().getSimpleName()
                : "unknown";

        String message = String.format("Invalid value '%s' for parameter '%s'. Expected type: %s",
                ex.getValue(), ex.getName(), expectedType);

        log.warn("Type mismatch: {} - Path: {}", message, request.getRequestURI());

        ErrorResponse response = ErrorResponse.builder()
                .code(ErrorCode.INVALID_PARAMETER.getCode())
                .message(message)
                .details(Map.of(
                        "parameter", ex.getName(),
                        "rejectedValue", String.valueOf(ex.getValue()),
                        "expectedType", expectedType
                ))
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    /**
     * Handle missing required request parameters
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {

        log.warn("Missing parameter: {} - Path: {}", ex.getParameterName(), request.getRequestURI());

        ErrorResponse response = ErrorResponse.builder()
                .code(ErrorCode.MISSING_REQUIRED_FIELD.getCode())
                .message(String.format("Required parameter '%s' is missing", ex.getParameterName()))
                .details(Map.of(
                        "parameter", ex.getParameterName(),
                        "expectedType", ex.getParameterType()
                ))
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    /**
     * Handle malformed JSON request body
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMessageNotReadableException(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        log.warn("Malformed JSON request - Path: {}", request.getRequestURI());

        ErrorResponse response = ErrorResponse.builder()
                .code(ErrorCode.MALFORMED_REQUEST.getCode())
                .message("Invalid JSON format in request body")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    /**
     * Handle unsupported HTTP method
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {

        log.warn("Method not supported: {} - Path: {}", ex.getMethod(), request.getRequestURI());

        ErrorResponse response = ErrorResponse.builder()
                .code("E2010")
                .message(String.format("HTTP method '%s' is not supported for this endpoint", ex.getMethod()))
                .details(Map.of(
                        "method", ex.getMethod(),
                        "supportedMethods", ex.getSupportedHttpMethods() != null
                                ? ex.getSupportedHttpMethods().toString()
                                : "unknown"
                ))
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(response);
    }

    /**
     * Handle unsupported media type
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpMediaTypeNotSupportedException(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request) {

        log.warn("Media type not supported: {} - Path: {}", ex.getContentType(), request.getRequestURI());

        ErrorResponse response = ErrorResponse.builder()
                .code("E2011")
                .message(String.format("Content type '%s' is not supported", ex.getContentType()))
                .details(Map.of(
                        "contentType", String.valueOf(ex.getContentType()),
                        "supportedMediaTypes", ex.getSupportedMediaTypes().toString()
                ))
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(response);
    }

    /**
     * Handle 404 - endpoint not found
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(
            NoHandlerFoundException ex,
            HttpServletRequest request) {

        log.warn("No handler found - Path: {}", request.getRequestURI());

        ErrorResponse response = ErrorResponse.builder()
                .code(ErrorCode.RESOURCE_NOT_FOUND.getCode())
                .message(String.format("No endpoint found for %s %s", ex.getHttpMethod(), ex.getRequestURL()))
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    // ==================== JPA/Database Exceptions ====================

    /**
     * Handle optimistic locking failures (concurrent modification)
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLockingFailureException(
            OptimisticLockingFailureException ex,
            HttpServletRequest request) {

        log.warn("Optimistic locking failure - Path: {}", request.getRequestURI());

        ErrorResponse response = ErrorResponse.builder()
                .code(ErrorCode.OPTIMISTIC_LOCK_FAILURE.getCode())
                .message("Resource was modified by another request. Please refresh and try again.")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }

    /**
     * Handle data integrity violations (unique constraints, foreign keys, etc.)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        log.warn("Data integrity violation - Path: {}", request.getRequestURI(), ex);

        // Try to determine if it's a duplicate key violation
        String message = "Data integrity violation";
        String code = ErrorCode.DATABASE_ERROR.getCode();
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        String exceptionMessage = ex.getMostSpecificCause().getMessage();
        if (exceptionMessage != null) {
            if (exceptionMessage.toLowerCase().contains("duplicate") ||
                    exceptionMessage.toLowerCase().contains("unique")) {
                message = "A record with the same unique value already exists";
                code = ErrorCode.DUPLICATE_RESOURCE.getCode();
                status = HttpStatus.CONFLICT;
            } else if (exceptionMessage.toLowerCase().contains("foreign key") ||
                    exceptionMessage.toLowerCase().contains("constraint")) {
                message = "Cannot perform this operation due to related data constraints";
                code = ErrorCode.BUSINESS_RULE_VIOLATION.getCode();
                status = HttpStatus.UNPROCESSABLE_ENTITY;
            }
        }

        ErrorResponse response = ErrorResponse.builder()
                .code(code)
                .message(message)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(status)
                .body(response);
    }

    // ==================== Generic Exception Handler ====================

    /**
     * Handle all other uncaught exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        String traceId = generateTraceId();

        log.error("Unexpected error occurred - Path: {}, TraceId: {}", request.getRequestURI(), traceId, ex);

        ErrorResponse response = ErrorResponse.builder()
                .code(ErrorCode.INTERNAL_ERROR.getCode())
                .message("An unexpected error occurred. Please try again later.")
                .path(request.getRequestURI())
                .traceId(traceId)
                .build();

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    // ==================== Helper Methods ====================

    /**
     * Log exception with appropriate level based on error type
     */
    private void logException(BaseApiException ex, HttpServletRequest request) {
        if (ex.getErrorCode().isServerError()) {
            log.error("API Exception [{}]: {} - Path: {}",
                    ex.getCode(), ex.getMessage(), request.getRequestURI(), ex);
        } else {
            log.warn("API Exception [{}]: {} - Path: {}, Details: {}",
                    ex.getCode(), ex.getMessage(), request.getRequestURI(), ex.getDetails());
        }
    }

    /**
     * Convert ConstraintViolation to FieldError
     */
    private FieldError toFieldError(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();
        // Extract field name from property path (e.g., "createUser.email" -> "email")
        String fieldName = propertyPath.contains(".")
                ? propertyPath.substring(propertyPath.lastIndexOf('.') + 1)
                : propertyPath;

        return FieldError.builder()
                .field(fieldName)
                .message(violation.getMessage())
                .rejectedValue(violation.getInvalidValue())
                .build();
    }

    /**
     * Generate a unique trace ID for error tracking
     */
    private String generateTraceId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
