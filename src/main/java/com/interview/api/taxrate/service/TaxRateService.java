package com.interview.api.taxrate.service;

import com.interview.api.taxrate.dto.TaxRateResponse;
import com.interview.api.taxrate.dto.TaxRateUpdateRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for tax rate operations
 * Provides unified access to tax rate data from cache, database, or external API
 */
public interface TaxRateService {

    /**
     * Gets the current effective tax rate for a category
     * Uses cache-first strategy with fallback to database and then external API
     *
     * @param categoryId The category ID
     * @return Optional containing the tax rate if found
     */
    Optional<BigDecimal> getTaxRate(Long categoryId);

    /**
     * Gets full tax rate information for a category
     *
     * @param categoryId The category ID
     * @return Optional containing TaxRateResponse if found
     */
    Optional<TaxRateResponse> getTaxRateInfo(Long categoryId);

    /**
     * Gets all tax rates
     *
     * @return List of all tax rate responses
     */
    List<TaxRateResponse> getAllTaxRates();

    /**
     * Processes a tax rate update from webhook
     * Validates the request, updates database and cache
     *
     * @param request The tax rate update request
     * @param eventId Optional event ID for idempotency
     * @return true if update was processed successfully
     */
    boolean processTaxRateUpdate(TaxRateUpdateRequest request, String eventId);

    /**
     * Synchronizes all tax rates from external API
     * Used for initial load and periodic full sync
     *
     * @return Number of tax rates synchronized
     */
    int syncAllTaxRates();

    /**
     * Synchronizes a specific category's tax rate from external API
     *
     * @param categoryId The category ID to sync
     * @return true if sync was successful
     */
    boolean syncTaxRate(Long categoryId);

    /**
     * Refreshes the cache for a specific category
     * Forces a reload from database
     *
     * @param categoryId The category ID to refresh
     */
    void refreshCache(Long categoryId);

    /**
     * Clears all cached tax rates
     */
    void clearCache();

    /**
     * Checks if the external tax rate API is available
     *
     * @return true if API is healthy
     */
    boolean isExternalApiAvailable();
}
