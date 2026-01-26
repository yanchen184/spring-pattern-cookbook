package com.interview.api.exception.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Field Error
 * Represents a validation error for a specific field.
 *
 * <p>Used in ValidationException to provide detailed field-level error information.</p>
 *
 * <p>JSON output example:</p>
 * <pre>
 * {
 *   "field": "email",
 *   "message": "Invalid email format",
 *   "rejectedValue": "invalid-email"
 * }
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FieldError {

    /**
     * The name of the field that failed validation
     */
    private String field;

    /**
     * The validation error message
     */
    private String message;

    /**
     * The value that was rejected (optional)
     */
    private Object rejectedValue;

    /**
     * The error code for this field error (optional)
     */
    private String code;

    // ==================== Factory Methods ====================

    /**
     * Create a field error with field name and message
     *
     * @param field the field name
     * @param message the error message
     * @return FieldError instance
     */
    public static FieldError of(String field, String message) {
        return FieldError.builder()
                .field(field)
                .message(message)
                .build();
    }

    /**
     * Create a field error with field name, message, and rejected value
     *
     * @param field the field name
     * @param message the error message
     * @param rejectedValue the value that was rejected
     * @return FieldError instance
     */
    public static FieldError of(String field, String message, Object rejectedValue) {
        return FieldError.builder()
                .field(field)
                .message(message)
                .rejectedValue(rejectedValue)
                .build();
    }

    /**
     * Create a field error with field name, message, rejected value, and code
     *
     * @param field the field name
     * @param message the error message
     * @param rejectedValue the value that was rejected
     * @param code the error code
     * @return FieldError instance
     */
    public static FieldError of(String field, String message, Object rejectedValue, String code) {
        return FieldError.builder()
                .field(field)
                .message(message)
                .rejectedValue(rejectedValue)
                .code(code)
                .build();
    }

    /**
     * Create from Spring's FieldError
     *
     * @param springFieldError Spring's FieldError object
     * @return FieldError instance
     */
    public static FieldError fromSpring(org.springframework.validation.FieldError springFieldError) {
        return FieldError.builder()
                .field(springFieldError.getField())
                .message(springFieldError.getDefaultMessage())
                .rejectedValue(springFieldError.getRejectedValue())
                .code(springFieldError.getCode())
                .build();
    }
}
