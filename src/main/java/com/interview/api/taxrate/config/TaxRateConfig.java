package com.interview.api.taxrate.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Configuration for tax rate module
 * Configures RestTemplate, scheduling, and retry mechanisms
 */
@Configuration
@EnableScheduling
@EnableRetry
public class TaxRateConfig {

    /**
     * Creates RestTemplate with configured timeouts
     * Used for external API calls
     */
    @Bean
    public RestTemplate taxRateRestTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofSeconds(30))
                .build();
    }
}
