package com.interview.api.taxrate.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for receiving tax rate update notifications via Webhook
 * Contains all necessary fields for validating and processing tax rate changes
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxRateUpdateRequest {

    /**
     * Unique identifier for the category whose tax rate is being updated
     */
    @NotNull(message = "Category ID is required")
    @JsonProperty("category_id")
    private Long categoryId;

    /**
     * The new tax rate value (as decimal, e.g., 0.05 for 5%)
     */
    @NotNull(message = "New tax rate is required")
    @DecimalMin(value = "0.0", message = "Tax rate must be at least 0")
    @DecimalMax(value = "1.0", message = "Tax rate must be at most 1 (100%)")
    @JsonProperty("new_tax_rate")
    private BigDecimal newTaxRate;

    /**
     * The datetime when this tax rate becomes effective
     * If null, the tax rate is effective immediately
     */
    @JsonProperty("effective_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime effectiveTime;

    /**
     * Optional event ID for idempotency checking
     */
    @JsonProperty("event_id")
    private String eventId;

    /**
     * Optional category name for reference/logging
     */
    @JsonProperty("category_name")
    private String categoryName;

    /**
     * Source system identifier
     */
    @JsonProperty("source_system")
    private String sourceSystem;
}
