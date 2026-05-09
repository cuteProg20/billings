package com.samwel.srlis.core.service.impl;

import com.samwel.srlis.core.service.RateLimiterService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding-window rate limiter (TC-PA02-03: 30 req/min per IP).
 *
 * Uses a ConcurrentHashMap of per-key timestamp queues.
 * Each queue holds the Instants of recent requests within the 60-second window.
 *
 * This implementation is suitable for a single-node deployment.
 * For multi-node / load-balanced deployments, swap this bean for a
 * Redis-backed implementation (e.g. Bucket4j + RedisProxyManager) without
 * changing the controller or the RateLimiterService interface.
 */
@Service
public class RateLimiterServiceImpl implements RateLimiterService {

    /** Window size in seconds. */
    private static final long WINDOW_SECONDS = 60L;

    /**
     * key  → sliding window of request timestamps.
     * key format: "{identifier}:{action}"  e.g.  "192.168.1.1:verify"
     */
    private final Map<String, Deque<Instant>> windows = new ConcurrentHashMap<>();

    /**
     * Returns true when the caller has exceeded maxRequests in the last 60 seconds.
     * Timestamps older than the window are evicted on every call to keep memory bounded.
     *
     * @param identifier  client IP address
     * @param action      logical action name (e.g. "verify")
     * @param maxRequests allowed requests per minute (TC-PA02-03: 30)
     */
    @Override
    public boolean isLimitExceeded(String identifier, String action, int maxRequests) {
        String key     = identifier + ":" + action;
        Instant now    = Instant.now();
        Instant cutoff = now.minusSeconds(WINDOW_SECONDS);

        Deque<Instant> timestamps = windows.computeIfAbsent(key, k -> new ArrayDeque<>());

        synchronized (timestamps) {
            // Evict timestamps outside the window
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= maxRequests) {
                return true;   // limit exceeded — do NOT record this attempt
            }

            timestamps.addLast(now);
            return false;
        }
    }
}
