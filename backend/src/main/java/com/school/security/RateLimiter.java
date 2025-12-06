package com.school.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limiter using Bucket4j
 * Implements token bucket algorithm for rate limiting
 */
@Component
public class RateLimiter {

    @Value("${rate-limit.login.capacity:5}")
    private int capacity;

    @Value("${rate-limit.login.tokens:5}")
    private int tokens;

    @Value("${rate-limit.login.duration:60}")
    private int duration;

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    /**
     * Resolve bucket for identifier (IP or username)
     */
    public Bucket resolveBucket(String identifier) {
        return cache.computeIfAbsent(identifier, k -> createNewBucket());
    }

    /**
     * Create new bucket with configured limits
     */
    private Bucket createNewBucket() {
        Bandwidth limit = Bandwidth.classic(
                capacity,
                Refill.intervally(tokens, Duration.ofSeconds(duration))
        );
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Try to consume a token
     * Returns true if request is allowed, false if rate limited
     */
    public boolean tryConsume(String identifier) {
        Bucket bucket = resolveBucket(identifier);
        return bucket.tryConsume(1);
    }

    /**
     * Get available tokens for identifier
     */
    public long getAvailableTokens(String identifier) {
        Bucket bucket = resolveBucket(identifier);
        return bucket.getAvailableTokens();
    }
}
