package com.interview.api.ratelimit.aspect;

import com.interview.api.ratelimit.annotation.RateLimit;
import com.interview.api.ratelimit.dto.RateLimitExceededException;
import com.interview.api.ratelimit.dto.RateLimitInfo;
import com.interview.api.ratelimit.resolver.UserKeyResolver;
import com.interview.api.ratelimit.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * Rate Limit Aspect
 * AOP aspect that enforces method-level rate limiting using the @RateLimit annotation
 *
 * This aspect intercepts methods annotated with @RateLimit and enforces
 * custom rate limits per endpoint. It works in addition to the global
 * rate limiting provided by RateLimitInterceptor.
 *
 * Order: Runs after authentication but before method execution
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@Slf4j
@Aspect
@Component
@Order(100) // Run after security aspects
@RequiredArgsConstructor
public class RateLimitAspect {

    private final RateLimitService rateLimitService;
    private final UserKeyResolver userKeyResolver;

    /**
     * Around advice for methods annotated with @RateLimit
     */
    @Around("@annotation(com.interview.api.ratelimit.annotation.RateLimit)")
    public Object enforceRateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
        // Skip if rate limiting is disabled
        if (!rateLimitService.isEnabled()) {
            return joinPoint.proceed();
        }

        // Get the RateLimit annotation
        RateLimit rateLimit = getRateLimitAnnotation(joinPoint);
        if (rateLimit == null) {
            return joinPoint.proceed();
        }

        // Get the HTTP request
        HttpServletRequest request = getCurrentRequest();
        if (request == null) {
            log.warn("Cannot enforce rate limit - no HTTP request context available");
            return joinPoint.proceed();
        }

        // Build the rate limit key
        String baseKey = userKeyResolver.resolve(request);
        String rateLimitKey = buildRateLimitKey(baseKey, rateLimit, joinPoint);

        // Check rate limit
        int limit = rateLimit.limit();
        int windowSeconds = rateLimit.windowSeconds();

        if (!rateLimitService.allowRequest(rateLimitKey, limit, windowSeconds)) {
            // Rate limit exceeded
            RateLimitInfo info = rateLimitService.getRateLimitInfo(rateLimitKey, limit, windowSeconds);
            String methodName = getMethodName(joinPoint);

            log.warn("Method-level rate limit exceeded for '{}' on method '{}': {}/{} requests",
                    rateLimitKey, methodName, info.getCurrentUsage(), limit);

            // Build error message
            String message = StringUtils.hasText(rateLimit.message())
                    ? rateLimit.message()
                    : String.format("Rate limit exceeded for endpoint '%s'. Limit: %d requests per %d seconds",
                            methodName, limit, windowSeconds);

            throw new RateLimitExceededException(message, rateLimitKey, info);
        }

        log.trace("Method-level rate limit check passed for key '{}' on method '{}'",
                rateLimitKey, getMethodName(joinPoint));

        // Proceed with method execution
        return joinPoint.proceed();
    }

    /**
     * Get the RateLimit annotation from the join point
     */
    private RateLimit getRateLimitAnnotation(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        return method.getAnnotation(RateLimit.class);
    }

    /**
     * Build the rate limit key for the method
     */
    private String buildRateLimitKey(String baseKey, RateLimit rateLimit, JoinPoint joinPoint) {
        if (!rateLimit.perEndpoint()) {
            // Use global rate limit bucket
            return baseKey;
        }

        // Build endpoint-specific key
        String suffix;
        if (StringUtils.hasText(rateLimit.key())) {
            suffix = rateLimit.key();
        } else {
            // Use class name and method name
            suffix = getMethodName(joinPoint);
        }

        return baseKey + ":method:" + suffix;
    }

    /**
     * Get the fully qualified method name
     */
    private String getMethodName(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        return signature.getDeclaringTypeName() + "." + signature.getName();
    }

    /**
     * Get the current HTTP request from the request context
     */
    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        return attributes.getRequest();
    }
}
