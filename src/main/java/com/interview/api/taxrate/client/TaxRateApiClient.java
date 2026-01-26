package com.interview.api.taxrate.client;

import com.interview.api.taxrate.dto.TaxRateResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * REST API Client for fetching tax rates from third-party tax rate system
 * Implements retry logic and proper error handling
 */
@Slf4j
@Component
public class TaxRateApiClient {

    private final RestTemplate restTemplate;

    @Value("${app.tax-rate.api.base-url:http://localhost:8081/api/v1}")
    private String baseUrl;

    @Value("${app.tax-rate.api.api-key:}")
    private String apiKey;

    @Value("${app.tax-rate.api.timeout-seconds:30}")
    private int timeoutSeconds;

    public TaxRateApiClient(@Qualifier("taxRateRestTemplate") RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Fetches tax rate for a specific category
     * Implements retry with exponential backoff for transient failures
     *
     * @param categoryId The category ID to fetch tax rate for
     * @return Optional containing TaxRateResponse if found, empty otherwise
     */
    @Retryable(
            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public Optional<TaxRateResponse> getTaxRate(Long categoryId) {
        String url = baseUrl + "/tax-rates/" + categoryId;
        log.debug("Fetching tax rate for category {} from {}", categoryId, url);

        try {
            HttpHeaders headers = createHeaders();
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<TaxRateResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    TaxRateResponse.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("Successfully fetched tax rate for category {}: {}",
                        categoryId, response.getBody().getTaxRate());
                return Optional.of(response.getBody());
            }

            log.warn("Received empty response for category {}", categoryId);
            return Optional.empty();

        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Tax rate not found for category {}", categoryId);
            return Optional.empty();
        } catch (HttpClientErrorException e) {
            log.error("Client error fetching tax rate for category {}: {} - {}",
                    categoryId, e.getStatusCode(), e.getMessage());
            throw new TaxRateApiException("Failed to fetch tax rate: " + e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            log.error("Server error fetching tax rate for category {}: {} - {}",
                    categoryId, e.getStatusCode(), e.getMessage());
            throw e; // Will be retried
        } catch (ResourceAccessException e) {
            log.error("Network error fetching tax rate for category {}: {}",
                    categoryId, e.getMessage());
            throw e; // Will be retried
        }
    }

    /**
     * Fetches all tax rates from the third-party system
     * Used for initial sync and periodic full refresh
     *
     * @return List of all tax rates, empty list on failure
     */
    @Retryable(
            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public List<TaxRateResponse> getAllTaxRates() {
        String url = baseUrl + "/tax-rates";
        log.debug("Fetching all tax rates from {}", url);

        try {
            HttpHeaders headers = createHeaders();
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<List<TaxRateResponse>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<List<TaxRateResponse>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("Successfully fetched {} tax rates", response.getBody().size());
                return response.getBody();
            }

            log.warn("Received empty response when fetching all tax rates");
            return Collections.emptyList();

        } catch (HttpClientErrorException e) {
            log.error("Client error fetching all tax rates: {} - {}",
                    e.getStatusCode(), e.getMessage());
            throw new TaxRateApiException("Failed to fetch tax rates: " + e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            log.error("Server error fetching all tax rates: {} - {}",
                    e.getStatusCode(), e.getMessage());
            throw e; // Will be retried
        } catch (ResourceAccessException e) {
            log.error("Network error fetching all tax rates: {}", e.getMessage());
            throw e; // Will be retried
        }
    }

    /**
     * Performs a health check on the tax rate API
     *
     * @return true if API is reachable and healthy
     */
    public boolean healthCheck() {
        String url = baseUrl + "/health";
        log.debug("Performing health check on {}", url);

        try {
            HttpHeaders headers = createHeaders();
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<Void> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    Void.class
            );

            boolean healthy = response.getStatusCode().is2xxSuccessful();
            log.debug("Tax rate API health check result: {}", healthy);
            return healthy;

        } catch (Exception e) {
            log.warn("Tax rate API health check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Creates HTTP headers with authentication
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        if (apiKey != null && !apiKey.isEmpty()) {
            headers.set("X-API-Key", apiKey);
        }

        return headers;
    }

    /**
     * Custom exception for API client errors
     */
    public static class TaxRateApiException extends RuntimeException {
        public TaxRateApiException(String message) {
            super(message);
        }

        public TaxRateApiException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
