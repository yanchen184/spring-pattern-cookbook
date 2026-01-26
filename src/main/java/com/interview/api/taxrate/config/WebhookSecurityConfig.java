package com.interview.api.taxrate.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * Security configuration for webhook endpoints
 * Includes request body caching filter for signature validation
 */
@Slf4j
@Configuration
public class WebhookSecurityConfig {

    @Value("${app.webhook.request-body-cache.enabled:true}")
    private boolean requestBodyCacheEnabled;

    /**
     * Registers a filter that caches request body for webhook endpoints
     * This allows reading the request body multiple times (for signature validation and parsing)
     */
    @Bean
    public FilterRegistrationBean<CachedBodyFilter> cachedBodyFilter() {
        FilterRegistrationBean<CachedBodyFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new CachedBodyFilter());
        registration.addUrlPatterns("/api/webhook/*");
        registration.setName("cachedBodyFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    /**
     * Filter that wraps HttpServletRequest to allow multiple reads of request body
     */
    @Slf4j
    public static class CachedBodyFilter implements Filter {

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {

            if (request instanceof HttpServletRequest httpRequest) {
                String contentType = httpRequest.getContentType();

                // Only cache JSON request bodies
                if (contentType != null && contentType.contains("application/json")) {
                    CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(httpRequest);
                    chain.doFilter(cachedRequest, response);
                    return;
                }
            }

            chain.doFilter(request, response);
        }
    }

    /**
     * HttpServletRequest wrapper that caches the request body
     */
    public static class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {

        private final byte[] cachedBody;

        public CachedBodyHttpServletRequest(HttpServletRequest request) throws IOException {
            super(request);
            // Read and cache the request body
            InputStream requestInputStream = request.getInputStream();
            this.cachedBody = requestInputStream.readAllBytes();
        }

        @Override
        public ServletInputStream getInputStream() {
            return new CachedBodyServletInputStream(this.cachedBody);
        }

        @Override
        public BufferedReader getReader() {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(this.cachedBody);
            return new BufferedReader(new InputStreamReader(byteArrayInputStream, StandardCharsets.UTF_8));
        }

        /**
         * Gets the cached body as a string
         */
        public String getCachedBodyAsString() {
            return new String(cachedBody, StandardCharsets.UTF_8);
        }
    }

    /**
     * ServletInputStream implementation that reads from cached byte array
     */
    public static class CachedBodyServletInputStream extends ServletInputStream {

        private final ByteArrayInputStream inputStream;

        public CachedBodyServletInputStream(byte[] cachedBody) {
            this.inputStream = new ByteArrayInputStream(cachedBody);
        }

        @Override
        public boolean isFinished() {
            return inputStream.available() == 0;
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setReadListener(ReadListener listener) {
            throw new UnsupportedOperationException("Read listener is not supported");
        }

        @Override
        public int read() {
            return inputStream.read();
        }
    }
}
