package com.interview.api.taxrate.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for tax rate information retrieved from third-party REST API
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxRateResponse {

    /**
     * Category identifier
     */
    @JsonProperty("category_id")
    private Long categoryId;

    /**
     * Category name
     */
    @JsonProperty("category_name")
    private String categoryName;

    /**
     * Current effective tax rate
     */
    @JsonProperty("tax_rate")
    private BigDecimal taxRate;

    /**
     * Timestamp when this tax rate became effective
     */
    @JsonProperty("effective_from")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime effectiveFrom;

    /**
     * Timestamp until this tax rate is valid (null means indefinitely)
     */
    @JsonProperty("effective_until")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime effectiveUntil;

    /**
     * Last modification timestamp
     */
    @JsonProperty("last_modified")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastModified;

    /**
     * Version number for optimistic locking
     */
    @JsonProperty("version")
    private Long version;

    /**
     * Source system that provided this rate
     */
    @JsonProperty("source")
    private String source;
}
