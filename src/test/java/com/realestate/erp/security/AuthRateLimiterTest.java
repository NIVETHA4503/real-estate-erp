package com.realestate.erp.security;

import com.realestate.erp.config.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthRateLimiterTest {

    private AuthRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        AppProperties properties = new AppProperties(
                "Real Estate ERP",
                "1.0.0",
                "UTC",
                new AppProperties.Cors(null, null, null, true, 3600),
                new AppProperties.Security(
                        new AppProperties.Security.Jwt(
                                "change-me-in-production-use-at-least-256-bit-secret-key",
                                900_000L,
                                604_800_000L,
                                "real-estate-erp",
                                "real-estate-erp-api"),
                        new AppProperties.Security.RateLimit(3, 60_000L)),
                new AppProperties.Pagination(0, 20, 100),
                new AppProperties.Storage("./storage"));
        rateLimiter = new AuthRateLimiter(properties);
    }

    @Test
    void allowsUpToLimitThenBlocks() {
        assertThat(rateLimiter.tryConsume("login:127.0.0.1")).isTrue();
        assertThat(rateLimiter.tryConsume("login:127.0.0.1")).isTrue();
        assertThat(rateLimiter.tryConsume("login:127.0.0.1")).isTrue();
        assertThat(rateLimiter.tryConsume("login:127.0.0.1")).isFalse();
    }
}
