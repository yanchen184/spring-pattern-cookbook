package com.interview.api.ratelimit;

import com.interview.api.ratelimit.resolver.UserKeyResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UserKeyResolver
 *
 * @author Interview API Demo
 * @version 1.0.0
 */
@DisplayName("UserKeyResolver Tests")
class UserKeyResolverTest {

    private UserKeyResolver resolver;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        resolver = new UserKeyResolver();
        request = new MockHttpServletRequest();
    }

    @Test
    @DisplayName("Should resolve key from Bearer token")
    void shouldResolveKeyFromBearerToken() {
        request.addHeader("Authorization", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9");

        String key = resolver.resolve(request);

        assertTrue(key.startsWith("rate_limit:jwt:"));
        assertNotNull(key);
    }

    @Test
    @DisplayName("Should resolve key from Basic auth")
    void shouldResolveKeyFromBasicAuth() {
        request.addHeader("Authorization", "Basic dXNlcm5hbWU6cGFzc3dvcmQ=");

        String key = resolver.resolve(request);

        assertTrue(key.startsWith("rate_limit:basic:"));
    }

    @Test
    @DisplayName("Should resolve key from X-User-Id header")
    void shouldResolveKeyFromUserIdHeader() {
        request.addHeader("X-User-Id", "user123");

        String key = resolver.resolve(request);

        assertEquals("rate_limit:user:user123", key);
    }

    @Test
    @DisplayName("Should resolve key from X-API-Key header")
    void shouldResolveKeyFromApiKeyHeader() {
        request.addHeader("X-API-Key", "my-api-key-123");

        String key = resolver.resolve(request);

        assertTrue(key.startsWith("rate_limit:apikey:"));
    }

    @Test
    @DisplayName("Should resolve key from IP address as fallback")
    void shouldResolveKeyFromIpAddress() {
        request.setRemoteAddr("192.168.1.100");

        String key = resolver.resolve(request);

        assertEquals("rate_limit:ip:192.168.1.100", key);
    }

    @Test
    @DisplayName("Should resolve key from X-Forwarded-For header")
    void shouldResolveKeyFromForwardedForHeader() {
        request.addHeader("X-Forwarded-For", "203.0.113.195, 70.41.3.18, 150.172.238.178");
        request.setRemoteAddr("127.0.0.1");

        String key = resolver.resolve(request);

        // Should use the first IP from X-Forwarded-For
        assertEquals("rate_limit:ip:203.0.113.195", key);
    }

    @Test
    @DisplayName("Should resolve key from X-Real-IP header")
    void shouldResolveKeyFromRealIpHeader() {
        request.addHeader("X-Real-IP", "10.0.0.50");
        request.setRemoteAddr("127.0.0.1");

        String key = resolver.resolve(request);

        assertEquals("rate_limit:ip:10.0.0.50", key);
    }

    @Test
    @DisplayName("Should normalize IPv6 localhost to 127.0.0.1")
    void shouldNormalizeIpv6Localhost() {
        request.setRemoteAddr("0:0:0:0:0:0:0:1");

        String key = resolver.resolve(request);

        assertEquals("rate_limit:ip:127.0.0.1", key);
    }

    @Test
    @DisplayName("Should prioritize Authorization over other headers")
    void shouldPrioritizeAuthorizationOverOtherHeaders() {
        request.addHeader("Authorization", "Bearer token123");
        request.addHeader("X-User-Id", "user456");
        request.addHeader("X-API-Key", "apikey789");

        String key = resolver.resolve(request);

        assertTrue(key.startsWith("rate_limit:jwt:"));
    }

    @Test
    @DisplayName("Should prioritize X-User-Id over X-API-Key")
    void shouldPrioritizeUserIdOverApiKey() {
        request.addHeader("X-User-Id", "user456");
        request.addHeader("X-API-Key", "apikey789");

        String key = resolver.resolve(request);

        assertEquals("rate_limit:user:user456", key);
    }

    @Test
    @DisplayName("Should resolve key with endpoint context")
    void shouldResolveKeyWithEndpointContext() {
        request.addHeader("X-User-Id", "user123");

        String key = resolver.resolveWithEndpoint(request, "/api/products");

        assertEquals("rate_limit:user:user123:/api/products", key);
    }

    @Test
    @DisplayName("Should return correct key type")
    void shouldReturnCorrectKeyType() {
        // Test Authorization
        request.addHeader("Authorization", "Bearer token");
        assertEquals("AUTHORIZATION", resolver.getKeyType(request));

        // Test X-User-Id
        request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", "user123");
        assertEquals("USER_ID", resolver.getKeyType(request));

        // Test X-API-Key
        request = new MockHttpServletRequest();
        request.addHeader("X-API-Key", "key123");
        assertEquals("API_KEY", resolver.getKeyType(request));

        // Test IP fallback
        request = new MockHttpServletRequest();
        assertEquals("IP_ADDRESS", resolver.getKeyType(request));
    }
}
