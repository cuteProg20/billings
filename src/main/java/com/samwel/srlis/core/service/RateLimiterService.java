package com.samwel.srlis.core.service;

public interface RateLimiterService {

    /**
     * PA-02: Returns true when the given key has exceeded maxRequests within a 1-minute window.
     * The key is typically composed of IP + action, e.g. "192.168.1.1:verify".
     *
     * @param identifier  caller identifier — usually the client IP address
     * @param action      logical action name used to namespace buckets (e.g. "verify")
     * @param maxRequests maximum allowed requests per minute (TC-PA02-03: 30)
     */
    boolean isLimitExceeded(String identifier, String action, int maxRequests);
}
