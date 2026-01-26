package com.interview.api.scheduler.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Configuration for the data export module.
 *
 * <p>Configures:</p>
 * <ul>
 *   <li>RestTemplate for HTTP communication with analytics API</li>
 *   <li>Timeout settings</li>
 *   <li>Request/response logging interceptors</li>
 * </ul>
 */
@Configuration
public class ExportConfig {

    /**
     * Configure RestTemplate for analytics API communication.
     * Includes timeout settings and logging interceptors.
     *
     * @param builder the RestTemplateBuilder
     * @return configured RestTemplate
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofSeconds(30))
                .interceptors(loggingInterceptor())
                .build();
    }

    /**
     * Create a logging interceptor for RestTemplate requests.
     * Logs request method, URL, and response status.
     *
     * @return list of interceptors
     */
    private List<ClientHttpRequestInterceptor> loggingInterceptor() {
        List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>();

        interceptors.add((request, body, execution) -> {
            org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger("ExportHttpClient");

            log.debug("Sending {} request to {}",
                    request.getMethod(), request.getURI());

            long startTime = System.currentTimeMillis();
            var response = execution.execute(request, body);
            long duration = System.currentTimeMillis() - startTime;

            log.debug("Received {} response from {} in {} ms",
                    response.getStatusCode(), request.getURI(), duration);

            return response;
        });

        return interceptors;
    }
}
