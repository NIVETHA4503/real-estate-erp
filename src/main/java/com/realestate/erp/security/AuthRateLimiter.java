package com.realestate.erp.security;

import com.realestate.erp.config.AppProperties;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory sliding-window rate limiter for authentication endpoints.
 * Replace with Redis-backed limiter for multi-instance production deployments.
 */
@Component
public class AuthRateLimiter {

    private final Map<String, Deque<Long>> attempts = new ConcurrentHashMap<>();
    private final int limit;
    private final long windowMs;

    public AuthRateLimiter(AppProperties appProperties) {
        AppProperties.Security.RateLimit rateLimit = appProperties.security().rateLimit();
        this.limit = rateLimit == null ? 20 : rateLimit.requests();
        this.windowMs = rateLimit == null ? 60_000L : rateLimit.windowMs();
    }

    public boolean tryConsume(String key) {
        long now = Instant.now().toEpochMilli();
        Deque<Long> timestamps = attempts.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() > windowMs) {
                timestamps.removeFirst();
            }
            if (timestamps.size() >= limit) {
                return false;
            }
            timestamps.addLast(now);
            return true;
        }
    }
}
