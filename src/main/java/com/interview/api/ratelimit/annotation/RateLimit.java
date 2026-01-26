package com.interview.api.ratelimit.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Rate Limit Annotation
 * Apply this annotation to controller methods to enforce custom rate limits
 *
 * This annotation allows method-level rate limiting with custom configurations,
 * overriding the global rate limit settings.
 *
 * Usage example:
 * <pre>
 * {@code
 * @RateLimit(limit = 100, windowSeconds = 60)  // 100 requests per minute
 * @GetMapping("/expensive-operation")
 * public ResponseEntity<Data> expensiveOperation() {
 *     // ...
 * }
 * }
 * </pre>
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * Maximum number of requests allowed within the time window
     * Default: 5000 (same as global default)
     *
     * @return Maximum request limit
     */
    int limit() default 5000;

    /**
     * Time window duration in seconds
     * Default: 3600 (1 hour)
     *
     * @return Window duration in seconds
     */
    int windowSeconds() default 3600;

    /**
     * Key suffix to differentiate this endpoint's rate limit bucket
     * If empty, uses the method name automatically
     *
     * @return Key suffix for rate limit bucket
     */
    String key() default "";

    /**
     * Whether to use a per-endpoint rate limit bucket
     * If true, rate limits are tracked per endpoint
     * If false, shares the global rate limit bucket
     *
     * Default: true (separate bucket per endpoint)
     *
     * @return true for per-endpoint limiting
     */
    boolean perEndpoint() default true;

    /**
     * Custom error message when rate limit is exceeded
     * If empty, uses default message
     *
     * @return Custom error message
     */
    String message() default "";
}
