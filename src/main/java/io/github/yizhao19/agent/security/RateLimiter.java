package io.github.yizhao19.agent.security;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 按调用方限流的令牌桶实现。
 * 每个调用方独立计数，避免单个调用方耗尽全局配额。
 */
public final class RateLimiter {

    private final int capacity;
    private final double refillPerMillis;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimiter(int capacity, Duration refillPeriod) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity 必须为正数");
        }
        this.capacity = capacity;
        this.refillPerMillis = (double) capacity / refillPeriod.toMillis();
    }

    public boolean tryAcquire(String callerId) {
        Bucket bucket = buckets.computeIfAbsent(callerId, id -> new Bucket(capacity));
        synchronized (bucket) {
            long now = System.currentTimeMillis();
            double refilled = (now - bucket.lastRefillMillis) * refillPerMillis;
            bucket.tokens = Math.min(capacity, bucket.tokens + refilled);
            bucket.lastRefillMillis = now;
            if (bucket.tokens >= 1.0) {
                bucket.tokens -= 1.0;
                return true;
            }
            return false;
        }
    }

    private static final class Bucket {
        private double tokens;
        private long lastRefillMillis = System.currentTimeMillis();

        private Bucket(double tokens) {
            this.tokens = tokens;
        }
    }
}
