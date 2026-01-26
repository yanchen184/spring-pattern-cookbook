package com.interview.api.taxrate.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.api.taxrate.cache.TaxRateCacheService;
import com.interview.api.taxrate.dto.TaxRateResponse;
import com.interview.api.taxrate.dto.TaxRateUpdateRequest;
import com.interview.api.taxrate.dto.WebhookResponse;
import com.interview.api.taxrate.dto.WebhookSignatureValidator;
import com.interview.api.taxrate.service.TaxRateService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controller for handling tax rate webhook notifications and providing tax rate query endpoints
 * Implements security measures including signature validation and IP whitelisting
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaxRateWebhookController {

    private final TaxRateService taxRateService;
    private final TaxRateCacheService cacheService;
    private final WebhookSignatureValidator signatureValidator;
    private final ObjectMapper objectMapper;

    @Value("${app.webhook.ip-whitelist:}")
    private Set<String> ipWhitelist;

    @Value("${app.webhook.ip-whitelist-enabled:false}")
    private boolean ipWhitelistEnabled;

    /**
     * Webhook endpoint for receiving tax rate update notifications
     * Validates signature, timestamp, and optionally IP address
     *
     * @param signature The HMAC-SHA256 signature from X-Webhook-Signature header
     * @param timestamp The Unix timestamp from X-Webhook-Timestamp header
     * @param request   The HTTP request (for IP validation and raw body access)
     * @return WebhookResponse indicating success or failure
     */
    @PostMapping("/webhook/tax-rate-update")
    public ResponseEntity<WebhookResponse> handleTaxRateUpdate(
            @RequestHeader(value = "X-Webhook-Signature", required = false) String signature,
            @RequestHeader(value = "X-Webhook-Timestamp", required = false) Long timestamp,
            HttpServletRequest request) {

        String eventId = request.getHeader("X-Event-Id");
        String clientIp = getClientIp(request);

        log.info("Received tax rate webhook from IP: {}, Event ID: {}", clientIp, eventId);

        // Step 1: IP whitelist validation (if enabled)
        if (ipWhitelistEnabled && !isIpAllowed(clientIp)) {
            log.warn("Webhook request rejected: IP {} not in whitelist", clientIp);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(WebhookResponse.rejected(eventId, "IP address not allowed", "IP_NOT_WHITELISTED"));
        }

        // Step 2: Validate required headers
        if (signature == null || timestamp == null) {
            log.warn("Webhook request rejected: Missing required headers");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(WebhookResponse.rejected(eventId, "Missing signature or timestamp header", "MISSING_HEADERS"));
        }

        try {
            // Step 3: Read raw request body for signature validation
            String rawBody = request.getReader().lines().collect(Collectors.joining());

            // Step 4: Validate signature and timestamp
            WebhookSignatureValidator.ValidationResult validationResult =
                    signatureValidator.validate(signature, timestamp, rawBody);

            if (!validationResult.isValid()) {
                log.warn("Webhook signature validation failed: {}", validationResult.getErrorMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(WebhookResponse.rejected(
                                eventId,
                                validationResult.getErrorMessage(),
                                validationResult.getErrorCode().name()
                        ));
            }

            // Step 5: Parse and validate request body
            TaxRateUpdateRequest updateRequest = objectMapper.readValue(rawBody, TaxRateUpdateRequest.class);

            // Step 6: Process the tax rate update
            boolean processed = taxRateService.processTaxRateUpdate(updateRequest, eventId);

            if (processed) {
                log.info("Successfully processed tax rate update for category {}",
                        updateRequest.getCategoryId());
                return ResponseEntity.ok(WebhookResponse.success(
                        eventId,
                        String.format("Tax rate updated for category %d", updateRequest.getCategoryId())
                ));
            } else {
                log.error("Failed to process tax rate update for category {}",
                        updateRequest.getCategoryId());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(WebhookResponse.failed(eventId, "Failed to process update", "PROCESSING_FAILED"));
            }

        } catch (Exception e) {
            log.error("Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(WebhookResponse.failed(eventId, "Internal processing error", "INTERNAL_ERROR"));
        }
    }

    /**
     * Alternative webhook endpoint that accepts pre-parsed JSON
     * Use this when request body filtering is handled by a servlet filter
     */
    @PostMapping("/webhook/tax-rate-update-json")
    public ResponseEntity<WebhookResponse> handleTaxRateUpdateJson(
            @RequestHeader(value = "X-Webhook-Signature", required = false) String signature,
            @RequestHeader(value = "X-Webhook-Timestamp", required = false) Long timestamp,
            @RequestHeader(value = "X-Event-Id", required = false) String eventId,
            @Valid @RequestBody TaxRateUpdateRequest updateRequest,
            HttpServletRequest request) {

        String clientIp = getClientIp(request);
        log.info("Received tax rate webhook (JSON) from IP: {}, Event ID: {}", clientIp, eventId);

        // IP whitelist validation
        if (ipWhitelistEnabled && !isIpAllowed(clientIp)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(WebhookResponse.rejected(eventId, "IP address not allowed", "IP_NOT_WHITELISTED"));
        }

        // For JSON endpoint, we assume signature validation is done at gateway/filter level
        // Or implement signature validation here if needed

        try {
            boolean processed = taxRateService.processTaxRateUpdate(updateRequest, eventId);

            if (processed) {
                return ResponseEntity.ok(WebhookResponse.success(
                        eventId,
                        String.format("Tax rate updated for category %d", updateRequest.getCategoryId())
                ));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(WebhookResponse.failed(eventId, "Failed to process update", "PROCESSING_FAILED"));
            }

        } catch (Exception e) {
            log.error("Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(WebhookResponse.failed(eventId, "Internal processing error", "INTERNAL_ERROR"));
        }
    }

    /**
     * GET endpoint to retrieve tax rate for a specific category
     */
    @GetMapping("/tax-rates/{categoryId}")
    public ResponseEntity<?> getTaxRate(@PathVariable Long categoryId) {
        log.debug("Fetching tax rate for category {}", categoryId);

        return taxRateService.getTaxRateInfo(categoryId)
                .map(response -> ResponseEntity.ok(response))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET endpoint to retrieve all tax rates
     */
    @GetMapping("/tax-rates")
    public ResponseEntity<List<TaxRateResponse>> getAllTaxRates() {
        log.debug("Fetching all tax rates");
        List<TaxRateResponse> taxRates = taxRateService.getAllTaxRates();
        return ResponseEntity.ok(taxRates);
    }

    /**
     * POST endpoint to manually trigger tax rate synchronization
     */
    @PostMapping("/tax-rates/sync")
    public ResponseEntity<?> syncTaxRates() {
        log.info("Manual tax rate sync triggered");

        try {
            int syncedCount = taxRateService.syncAllTaxRates();
            return ResponseEntity.ok()
                    .body(String.format("Synchronized %d tax rates", syncedCount));
        } catch (Exception e) {
            log.error("Failed to sync tax rates: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to sync tax rates: " + e.getMessage());
        }
    }

    /**
     * GET endpoint for cache statistics
     */
    @GetMapping("/tax-rates/cache/stats")
    public ResponseEntity<TaxRateCacheService.CacheStats> getCacheStats() {
        return ResponseEntity.ok(cacheService.getStats());
    }

    /**
     * DELETE endpoint to clear cache
     */
    @DeleteMapping("/tax-rates/cache")
    public ResponseEntity<Void> clearCache() {
        log.info("Cache clear requested");
        taxRateService.clearCache();
        return ResponseEntity.noContent().build();
    }

    /**
     * GET endpoint for health check
     */
    @GetMapping("/tax-rates/health")
    public ResponseEntity<?> healthCheck() {
        boolean externalApiAvailable = taxRateService.isExternalApiAvailable();
        TaxRateCacheService.CacheStats cacheStats = cacheService.getStats();

        return ResponseEntity.ok()
                .body(new HealthStatus(
                        "UP",
                        externalApiAvailable ? "AVAILABLE" : "UNAVAILABLE",
                        cacheStats.activeEntries()
                ));
    }

    /**
     * Extracts client IP address, handling proxy headers
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // Take the first IP in case of multiple proxies
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    /**
     * Checks if the given IP is in the whitelist
     */
    private boolean isIpAllowed(String ip) {
        if (ipWhitelist == null || ipWhitelist.isEmpty()) {
            return true; // No whitelist configured, allow all
        }
        return ipWhitelist.contains(ip);
    }

    /**
     * Health status response object
     */
    public record HealthStatus(String status, String externalApi, int cachedEntries) {
    }
}
