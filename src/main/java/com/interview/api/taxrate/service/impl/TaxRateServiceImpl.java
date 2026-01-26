package com.interview.api.taxrate.service.impl;

import com.interview.api.entity.ProductCategory;
import com.interview.api.repository.ProductCategoryRepository;
import com.interview.api.taxrate.cache.TaxRateCacheService;
import com.interview.api.taxrate.client.TaxRateApiClient;
import com.interview.api.taxrate.dto.TaxRateResponse;
import com.interview.api.taxrate.dto.TaxRateUpdateRequest;
import com.interview.api.taxrate.service.TaxRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of TaxRateService
 * Manages tax rate data with cache-first strategy and fallback mechanisms
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaxRateServiceImpl implements TaxRateService {

    private final ProductCategoryRepository categoryRepository;
    private final TaxRateCacheService cacheService;
    private final TaxRateApiClient apiClient;

    /**
     * Gets tax rate using cache-first strategy:
     * 1. Check cache
     * 2. If not in cache, check database
     * 3. If not in database, fetch from external API
     */
    @Override
    public Optional<BigDecimal> getTaxRate(Long categoryId) {
        // Step 1: Check cache
        Optional<BigDecimal> cachedRate = cacheService.getTaxRate(categoryId);
        if (cachedRate.isPresent()) {
            log.debug("Tax rate for category {} found in cache: {}", categoryId, cachedRate.get());
            return cachedRate;
        }

        // Step 2: Check database and update cache
        Optional<ProductCategory> category = categoryRepository.findById(categoryId);
        if (category.isPresent()) {
            BigDecimal taxRate = category.get().getTaxRate();
            // Update cache with database value
            TaxRateResponse response = convertToResponse(category.get());
            cacheService.put(response);
            log.debug("Tax rate for category {} loaded from database: {}", categoryId, taxRate);
            return Optional.of(taxRate);
        }

        // Step 3: Fetch from external API (if category doesn't exist locally)
        log.debug("Category {} not found locally, attempting external API fetch", categoryId);
        try {
            Optional<TaxRateResponse> apiResponse = apiClient.getTaxRate(categoryId);
            if (apiResponse.isPresent()) {
                cacheService.put(apiResponse.get());
                return Optional.of(apiResponse.get().getTaxRate());
            }
        } catch (Exception e) {
            log.error("Failed to fetch tax rate from external API for category {}: {}",
                    categoryId, e.getMessage());
        }

        return Optional.empty();
    }

    @Override
    public Optional<TaxRateResponse> getTaxRateInfo(Long categoryId) {
        // Check cache first
        Optional<TaxRateResponse> cached = cacheService.get(categoryId);
        if (cached.isPresent()) {
            return cached;
        }

        // Check database
        Optional<ProductCategory> category = categoryRepository.findById(categoryId);
        if (category.isPresent()) {
            TaxRateResponse response = convertToResponse(category.get());
            cacheService.put(response);
            return Optional.of(response);
        }

        // Try external API
        try {
            Optional<TaxRateResponse> apiResponse = apiClient.getTaxRate(categoryId);
            apiResponse.ifPresent(cacheService::put);
            return apiResponse;
        } catch (Exception e) {
            log.error("Failed to fetch tax rate info from external API: {}", e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<TaxRateResponse> getAllTaxRates() {
        List<TaxRateResponse> responses = new ArrayList<>();

        // Get all from database
        List<ProductCategory> categories = categoryRepository.findAll();
        for (ProductCategory category : categories) {
            TaxRateResponse response = convertToResponse(category);
            responses.add(response);
            cacheService.put(response);
        }

        return responses;
    }

    /**
     * Processes webhook tax rate update with idempotency check
     */
    @Override
    @Transactional
    public boolean processTaxRateUpdate(TaxRateUpdateRequest request, String eventId) {
        // Idempotency check
        if (eventId != null && cacheService.isEventProcessed(eventId)) {
            log.info("Event {} already processed, skipping", eventId);
            return true;
        }

        Long categoryId = request.getCategoryId();
        BigDecimal newTaxRate = request.getNewTaxRate();
        LocalDateTime effectiveTime = request.getEffectiveTime();

        log.info("Processing tax rate update for category {}: {} -> effective at {}",
                categoryId, newTaxRate, effectiveTime);

        try {
            // Check if update should be applied now or scheduled
            if (effectiveTime != null && effectiveTime.isAfter(LocalDateTime.now())) {
                log.info("Tax rate update for category {} is scheduled for future: {}",
                        categoryId, effectiveTime);
                // In production, you might want to store this for scheduled application
                // For now, we'll just log and return
                return true;
            }

            // Find and update category
            Optional<ProductCategory> categoryOpt = categoryRepository.findById(categoryId);
            if (categoryOpt.isEmpty()) {
                log.warn("Category {} not found for tax rate update", categoryId);
                return false;
            }

            ProductCategory category = categoryOpt.get();
            BigDecimal oldTaxRate = category.getTaxRate();

            // Update database
            category.setTaxRate(newTaxRate);
            categoryRepository.save(category);

            // Update cache
            TaxRateResponse response = convertToResponse(category);
            cacheService.put(response);

            // Mark event as processed
            if (eventId != null) {
                cacheService.markEventProcessed(eventId);
            }

            log.info("Successfully updated tax rate for category {} from {} to {}",
                    categoryId, oldTaxRate, newTaxRate);
            return true;

        } catch (Exception e) {
            log.error("Failed to process tax rate update for category {}: {}",
                    categoryId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public int syncAllTaxRates() {
        log.info("Starting full tax rate synchronization from external API");

        try {
            List<TaxRateResponse> externalRates = apiClient.getAllTaxRates();
            if (externalRates.isEmpty()) {
                log.warn("No tax rates received from external API");
                return 0;
            }

            int syncedCount = 0;
            for (TaxRateResponse externalRate : externalRates) {
                try {
                    if (syncSingleTaxRate(externalRate)) {
                        syncedCount++;
                    }
                } catch (Exception e) {
                    log.error("Failed to sync tax rate for category {}: {}",
                            externalRate.getCategoryId(), e.getMessage());
                }
            }

            // Update cache with all synced rates
            cacheService.putAll(externalRates);

            log.info("Completed tax rate sync: {} of {} rates synchronized",
                    syncedCount, externalRates.size());
            return syncedCount;

        } catch (Exception e) {
            log.error("Failed to sync all tax rates: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    @Transactional
    public boolean syncTaxRate(Long categoryId) {
        log.debug("Syncing tax rate for category {} from external API", categoryId);

        try {
            Optional<TaxRateResponse> externalRate = apiClient.getTaxRate(categoryId);
            if (externalRate.isEmpty()) {
                log.warn("Tax rate not found in external API for category {}", categoryId);
                return false;
            }

            return syncSingleTaxRate(externalRate.get());

        } catch (Exception e) {
            log.error("Failed to sync tax rate for category {}: {}", categoryId, e.getMessage());
            return false;
        }
    }

    /**
     * Syncs a single tax rate from external response to local database
     */
    private boolean syncSingleTaxRate(TaxRateResponse externalRate) {
        Long categoryId = externalRate.getCategoryId();
        Optional<ProductCategory> categoryOpt = categoryRepository.findById(categoryId);

        if (categoryOpt.isPresent()) {
            // Update existing category
            ProductCategory category = categoryOpt.get();
            if (!category.getTaxRate().equals(externalRate.getTaxRate())) {
                log.info("Updating tax rate for category {} from {} to {}",
                        categoryId, category.getTaxRate(), externalRate.getTaxRate());
                category.setTaxRate(externalRate.getTaxRate());
                categoryRepository.save(category);
            }
            cacheService.put(externalRate);
            return true;
        } else {
            // Category doesn't exist locally - just cache the rate
            log.debug("Category {} not found locally, caching external rate only", categoryId);
            cacheService.put(externalRate);
            return true;
        }
    }

    @Override
    public void refreshCache(Long categoryId) {
        cacheService.evict(categoryId);
        // Force reload from database
        Optional<ProductCategory> category = categoryRepository.findById(categoryId);
        category.ifPresent(c -> cacheService.put(convertToResponse(c)));
        log.debug("Refreshed cache for category {}", categoryId);
    }

    @Override
    public void clearCache() {
        cacheService.clear();
        log.info("Cleared all tax rate cache");
    }

    @Override
    public boolean isExternalApiAvailable() {
        return apiClient.healthCheck();
    }

    /**
     * Converts ProductCategory entity to TaxRateResponse DTO
     */
    private TaxRateResponse convertToResponse(ProductCategory category) {
        return TaxRateResponse.builder()
                .categoryId(category.getCategoryId())
                .categoryName(category.getCategoryName())
                .taxRate(category.getTaxRate())
                .effectiveFrom(category.getCreatedAt())
                .lastModified(category.getUpdatedAt())
                .source("LOCAL")
                .build();
    }
}
