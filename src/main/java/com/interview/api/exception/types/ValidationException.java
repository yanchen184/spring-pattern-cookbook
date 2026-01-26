package com.interview.api.exception.types;

import com.interview.api.exception.base.BaseApiException;
import com.interview.api.exception.code.ErrorCode;
import com.interview.api.exception.response.ErrorResponse;
import com.interview.api.exception.response.FieldError;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Validation Exception (HTTP 400)
 * Thrown when request data fails validation rules.
 *
 * <p>Supports field-level error details for providing specific validation feedback.</p>
 *
 * <p>Usage examples:</p>
 * <pre>
 * // Single field error
 * throw ValidationException.forField("email", "Invalid email format", "invalid-email");
 *
 * // Multiple field errors
 * List&lt;FieldError&gt; errors = List.of(
 *     FieldError.of("email", "Invalid email format", "invalid"),
 *     FieldError.of("age", "Must be positive", -1)
 * );
 * throw new ValidationException(errors);
 *
 * // Using builder pattern
 * throw ValidationException.builder()
 *     .field("email", "Invalid email format", "invalid")
 *     .field("age", "Must be positive", -1)
 *     .build();
 * </pre>
 */
@Getter
public class ValidationException extends BaseApiException {

    /**
     * List of field-specific validation errors
     */
    private final List<FieldError> fieldErrors;

    /**
     * Construct with error code
     *
     * @param errorCode the error code
     */
    public ValidationException(ErrorCode errorCode) {
        super(errorCode);
        this.fieldErrors = Collections.emptyList();
    }

    /**
     * Construct with error code and message
     *
     * @param errorCode the error code
     * @param message custom message
     */
    public ValidationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
        this.fieldErrors = Collections.emptyList();
    }

    /**
     * Construct with field errors
     *
     * @param fieldErrors list of field-specific errors
     */
    public ValidationException(List<FieldError> fieldErrors) {
        super(ErrorCode.INVALID_INPUT, buildMessage(fieldErrors));
        this.fieldErrors = fieldErrors != null ? List.copyOf(fieldErrors) : Collections.emptyList();
    }

    /**
     * Construct with error code and field errors
     *
     * @param errorCode the error code
     * @param fieldErrors list of field-specific errors
     */
    public ValidationException(ErrorCode errorCode, List<FieldError> fieldErrors) {
        super(errorCode, buildMessage(fieldErrors));
        this.fieldErrors = fieldErrors != null ? List.copyOf(fieldErrors) : Collections.emptyList();
    }

    /**
     * Construct with error code, custom message, and field errors
     *
     * @param errorCode the error code
     * @param message custom message
     * @param fieldErrors list of field-specific errors
     */
    public ValidationException(ErrorCode errorCode, String message, List<FieldError> fieldErrors) {
        super(errorCode, message);
        this.fieldErrors = fieldErrors != null ? List.copyOf(fieldErrors) : Collections.emptyList();
    }

    // ==================== Factory Methods ====================

    /**
     * Create validation exception for a single field
     *
     * @param field the field name
     * @param message the error message
     * @param rejectedValue the rejected value
     * @return ValidationException for single field
     */
    public static ValidationException forField(String field, String message, Object rejectedValue) {
        return new ValidationException(List.of(FieldError.of(field, message, rejectedValue)));
    }

    /**
     * Create validation exception for a single field without rejected value
     *
     * @param field the field name
     * @param message the error message
     * @return ValidationException for single field
     */
    public static ValidationException forField(String field, String message) {
        return new ValidationException(List.of(FieldError.of(field, message)));
    }

    /**
     * Create validation exception for missing required field
     *
     * @param field the missing field name
     * @return ValidationException for missing field
     */
    public static ValidationException missingField(String field) {
        return new ValidationException(
                ErrorCode.MISSING_REQUIRED_FIELD,
                String.format("Required field '%s' is missing", field),
                List.of(FieldError.of(field, "This field is required"))
        );
    }

    /**
     * Create validation exception for invalid format
     *
     * @param field the field name
     * @param expectedFormat the expected format description
     * @param rejectedValue the rejected value
     * @return ValidationException for invalid format
     */
    public static ValidationException invalidFormat(String field, String expectedFormat, Object rejectedValue) {
        return new ValidationException(
                ErrorCode.INVALID_FORMAT,
                String.format("Invalid format for field '%s'. Expected: %s", field, expectedFormat),
                List.of(FieldError.of(field, "Invalid format. Expected: " + expectedFormat, rejectedValue))
        );
    }

    /**
     * Create a builder for constructing validation exception with multiple fields
     *
     * @return new ValidationExceptionBuilder
     */
    public static ValidationExceptionBuilder builder() {
        return new ValidationExceptionBuilder();
    }

    // ==================== Override Methods ====================

    @Override
    public ErrorResponse toErrorResponse() {
        Map<String, Object> details = fieldErrors.isEmpty()
                ? null
                : Map.of("fields", fieldErrors);

        return ErrorResponse.builder()
                .code(getCode())
                .message(getMessage())
                .details(details)
                .timestamp(getTimestamp())
                .build();
    }

    @Override
    public ErrorResponse toErrorResponse(String path) {
        Map<String, Object> details = fieldErrors.isEmpty()
                ? null
                : Map.of("fields", fieldErrors);

        return ErrorResponse.builder()
                .code(getCode())
                .message(getMessage())
                .details(details)
                .timestamp(getTimestamp())
                .path(path)
                .build();
    }

    // ==================== Helper Methods ====================

    private static String buildMessage(List<FieldError> fieldErrors) {
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            return "Validation failed";
        }
        return String.format("Validation failed for %d field(s)", fieldErrors.size());
    }

    // ==================== Builder ====================

    /**
     * Builder for constructing ValidationException with multiple field errors
     */
    public static class ValidationExceptionBuilder {
        private ErrorCode errorCode = ErrorCode.INVALID_INPUT;
        private String message;
        private final List<FieldError> fieldErrors = new ArrayList<>();

        /**
         * Set the error code
         */
        public ValidationExceptionBuilder errorCode(ErrorCode errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        /**
         * Set custom message
         */
        public ValidationExceptionBuilder message(String message) {
            this.message = message;
            return this;
        }

        /**
         * Add a field error
         */
        public ValidationExceptionBuilder field(String field, String message) {
            this.fieldErrors.add(FieldError.of(field, message));
            return this;
        }

        /**
         * Add a field error with rejected value
         */
        public ValidationExceptionBuilder field(String field, String message, Object rejectedValue) {
            this.fieldErrors.add(FieldError.of(field, message, rejectedValue));
            return this;
        }

        /**
         * Add a FieldError object
         */
        public ValidationExceptionBuilder fieldError(FieldError fieldError) {
            this.fieldErrors.add(fieldError);
            return this;
        }

        /**
         * Add multiple field errors
         */
        public ValidationExceptionBuilder fieldErrors(List<FieldError> fieldErrors) {
            this.fieldErrors.addAll(fieldErrors);
            return this;
        }

        /**
         * Build the ValidationException
         */
        public ValidationException build() {
            if (message != null) {
                return new ValidationException(errorCode, message, fieldErrors);
            }
            return new ValidationException(errorCode, fieldErrors);
        }
    }
}
