package com.interview.api.taxrate.dto;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;

/**
 * Validates webhook signatures using HMAC-SHA256
 * Provides security against request tampering and replay attacks
 */
@Slf4j
@Component
public class WebhookSignatureValidator {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String SIGNATURE_PREFIX = "sha256=";

    @Value("${app.webhook.secret-key:default-webhook-secret-key-change-in-production}")
    private String secretKey;

    @Value("${app.webhook.timestamp-tolerance-seconds:300}")
    private long timestampToleranceSeconds;

    /**
     * Validates the webhook signature and timestamp
     *
     * @param signature  The signature from X-Webhook-Signature header
     * @param timestamp  The timestamp from X-Webhook-Timestamp header (Unix epoch in seconds)
     * @param payload    The raw request body
     * @return ValidationResult containing success status and any error message
     */
    public ValidationResult validate(String signature, long timestamp, String payload) {
        // Step 1: Validate timestamp to prevent replay attacks
        ValidationResult timestampResult = validateTimestamp(timestamp);
        if (!timestampResult.isValid()) {
            return timestampResult;
        }

        // Step 2: Validate signature
        return validateSignature(signature, timestamp, payload);
    }

    /**
     * Validates that the timestamp is within acceptable tolerance
     * Prevents replay attacks using old captured requests
     */
    private ValidationResult validateTimestamp(long timestamp) {
        long currentTime = Instant.now().getEpochSecond();
        long timeDifference = Math.abs(currentTime - timestamp);

        if (timeDifference > timestampToleranceSeconds) {
            log.warn("Webhook timestamp validation failed. Current: {}, Received: {}, Difference: {}s, Tolerance: {}s",
                    currentTime, timestamp, timeDifference, timestampToleranceSeconds);
            return ValidationResult.failure(
                    ValidationErrorCode.TIMESTAMP_EXPIRED,
                    String.format("Request timestamp is outside acceptable window (%d seconds)", timestampToleranceSeconds)
            );
        }

        return ValidationResult.success();
    }

    /**
     * Validates the HMAC-SHA256 signature
     * The signature is computed as: HMAC-SHA256(timestamp + "." + payload, secretKey)
     */
    private ValidationResult validateSignature(String providedSignature, long timestamp, String payload) {
        if (providedSignature == null || providedSignature.isEmpty()) {
            log.warn("Webhook signature is missing");
            return ValidationResult.failure(
                    ValidationErrorCode.SIGNATURE_MISSING,
                    "Signature header is missing"
            );
        }

        try {
            // Compute expected signature
            String signedPayload = timestamp + "." + payload;
            String expectedSignature = computeSignature(signedPayload);

            // Handle both prefixed and non-prefixed signatures
            String normalizedProvidedSignature = providedSignature.startsWith(SIGNATURE_PREFIX)
                    ? providedSignature.substring(SIGNATURE_PREFIX.length())
                    : providedSignature;

            // Use constant-time comparison to prevent timing attacks
            if (!MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    normalizedProvidedSignature.getBytes(StandardCharsets.UTF_8))) {
                log.warn("Webhook signature mismatch. Expected: {}, Provided: {}",
                        maskSignature(expectedSignature), maskSignature(normalizedProvidedSignature));
                return ValidationResult.failure(
                        ValidationErrorCode.SIGNATURE_INVALID,
                        "Invalid signature"
                );
            }

            log.debug("Webhook signature validated successfully");
            return ValidationResult.success();

        } catch (Exception e) {
            log.error("Error validating webhook signature", e);
            return ValidationResult.failure(
                    ValidationErrorCode.VALIDATION_ERROR,
                    "Signature validation error: " + e.getMessage()
            );
        }
    }

    /**
     * Computes HMAC-SHA256 signature for the given payload
     */
    private String computeSignature(String payload) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(HMAC_SHA256);
        SecretKeySpec secretKeySpec = new SecretKeySpec(
                secretKey.getBytes(StandardCharsets.UTF_8),
                HMAC_SHA256
        );
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hash);
    }

    /**
     * Converts byte array to hexadecimal string
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * Masks signature for secure logging (shows first and last 4 characters)
     */
    private String maskSignature(String signature) {
        if (signature == null || signature.length() < 12) {
            return "***";
        }
        return signature.substring(0, 4) + "..." + signature.substring(signature.length() - 4);
    }

    /**
     * Generates a signature for testing purposes
     * Should only be used in development/testing environments
     */
    public String generateSignature(long timestamp, String payload) {
        try {
            String signedPayload = timestamp + "." + payload;
            return SIGNATURE_PREFIX + computeSignature(signedPayload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate signature", e);
        }
    }

    /**
     * Result of webhook validation
     */
    public static class ValidationResult {
        private final boolean valid;
        private final ValidationErrorCode errorCode;
        private final String errorMessage;

        private ValidationResult(boolean valid, ValidationErrorCode errorCode, String errorMessage) {
            this.valid = valid;
            this.errorCode = errorCode;
            this.errorMessage = errorMessage;
        }

        public static ValidationResult success() {
            return new ValidationResult(true, null, null);
        }

        public static ValidationResult failure(ValidationErrorCode code, String message) {
            return new ValidationResult(false, code, message);
        }

        public boolean isValid() {
            return valid;
        }

        public ValidationErrorCode getErrorCode() {
            return errorCode;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    /**
     * Error codes for validation failures
     */
    public enum ValidationErrorCode {
        TIMESTAMP_EXPIRED,
        SIGNATURE_MISSING,
        SIGNATURE_INVALID,
        VALIDATION_ERROR
    }
}
