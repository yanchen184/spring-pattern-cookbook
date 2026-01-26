package com.interview.api.scheduler.client;

import com.interview.api.exception.types.ExternalServiceException;
import com.interview.api.scheduler.dto.PurchaseDataBatch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

/**
 * Client for communicating with the Analytics API.
 * Handles sending purchase data batches to the external analytics system.
 *
 * <p>Features:</p>
 * <ul>
 *   <li>Automatic retry on transient failures</li>
 *   <li>Configurable timeout and endpoints</li>
 *   <li>Comprehensive error handling</li>
 *   <li>Request/response logging</li>
 * </ul>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AnalyticsApiClient {

    private final RestTemplate restTemplate;

    @Value("${app.data-export.analytics-api-url:http://localhost:8082/api/v1}")
    private String analyticsApiUrl;

    @Value("${app.data-export.api-key:}")
    private String apiKey;

    @Value("${app.data-export.timeout-ms:30000}")
    private int timeoutMs;

    private static final String PURCHASE_DATA_ENDPOINT = "/purchase-data";
    private static final String HEALTH_CHECK_ENDPOINT = "/health";

    /**
     * Send purchase data batch to the analytics system.
     * Automatically retries on transient failures (network issues, 5xx errors).
     *
     * @param batch the purchase data batch to send
     * @throws ExternalServiceException if the request fails after all retries
     */
    @Retryable(
            retryFor = {ExternalServiceException.class, ResourceAccessException.class},
            noRetryFor = {HttpClientErrorException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public void sendPurchaseData(PurchaseDataBatch batch) {
        String url = analyticsApiUrl + PURCHASE_DATA_ENDPOINT;

        log.info("Sending purchase data batch {} with {} records to {}",
                batch.getBatchId(), batch.getTotalRecords(), url);

        try {
            HttpHeaders headers = createHeaders();
            HttpEntity<PurchaseDataBatch> request = new HttpEntity<>(batch, headers);

            long startTime = System.currentTimeMillis();

            ResponseEntity<Void> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Void.class
            );

            long duration = System.currentTimeMillis() - startTime;

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Successfully sent batch {} to analytics API in {} ms",
                        batch.getBatchId(), duration);
            } else {
                log.warn("Analytics API returned non-success status: {}",
                        response.getStatusCode());
                throw ExternalServiceException.apiError(
                        "AnalyticsAPI",
                        response.getStatusCode().value(),
                        "Unexpected response status"
                );
            }

        } catch (HttpClientErrorException e) {
            // 4xx errors - do not retry
            log.error("Client error sending batch {}: {} - {}",
                    batch.getBatchId(), e.getStatusCode(), e.getResponseBodyAsString());
            throw ExternalServiceException.apiError(
                    "AnalyticsAPI",
                    e.getStatusCode().value(),
                    e.getResponseBodyAsString()
            );

        } catch (HttpServerErrorException e) {
            // 5xx errors - retry
            log.error("Server error sending batch {}: {} - {}",
                    batch.getBatchId(), e.getStatusCode(), e.getResponseBodyAsString());
            throw ExternalServiceException.serviceUnavailable("AnalyticsAPI", e);

        } catch (ResourceAccessException e) {
            // Network/timeout errors - retry
            log.error("Network error sending batch {}: {}",
                    batch.getBatchId(), e.getMessage());
            throw ExternalServiceException.timeout("AnalyticsAPI", timeoutMs, e);

        } catch (Exception e) {
            log.error("Unexpected error sending batch {}: {}",
                    batch.getBatchId(), e.getMessage(), e);
            throw ExternalServiceException.serviceUnavailable("AnalyticsAPI", e);
        }
    }

    /**
     * Check if the analytics API is healthy and reachable.
     *
     * @return true if the API is healthy, false otherwise
     */
    public boolean isHealthy() {
        String url = analyticsApiUrl + HEALTH_CHECK_ENDPOINT;

        try {
            HttpHeaders headers = createHeaders();
            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<Void> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    Void.class
            );

            return response.getStatusCode().is2xxSuccessful();

        } catch (Exception e) {
            log.warn("Analytics API health check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Create HTTP headers for API requests.
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);

        if (apiKey != null && !apiKey.isEmpty()) {
            headers.set("X-API-Key", apiKey);
        }

        // Add request tracing headers
        headers.set("X-Request-Source", "interview-api-demo");
        headers.set("X-Request-Timestamp", String.valueOf(System.currentTimeMillis()));

        return headers;
    }

    /**
     * Get the configured analytics API URL.
     */
    public String getAnalyticsApiUrl() {
        return analyticsApiUrl;
    }
}
