package com.axog.crm.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
public class TokenBlacklistService {

    @Autowired
    private StringRedisTemplate redis;

    // Fallback cache for when Redis goes offline
    private final Map<String, Long> fallbackCache = new ConcurrentHashMap<>();

    public void blacklistToken(String token, long expiryMs) {
        try {
            redis.opsForValue().set(
                    "blacklist:" + token,
                    "true",
                    Duration.ofMillis(expiryMs));
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(TokenBlacklistService.class)
                .error("Redis error in blacklistToken. Using memory fallback: {}", e.getMessage());
            fallbackCache.put(token, System.currentTimeMillis() + expiryMs);
        }
    }

    public boolean isBlacklisted(String token) {
        try {
            return Boolean.TRUE.equals(redis.hasKey("blacklist:" + token));
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(TokenBlacklistService.class)
                .error("Redis error in isBlacklisted. Checking memory fallback: {}", e.getMessage());
            
            // Check fallback map and evict gracefully
            Long expiry = fallbackCache.get(token);
            if (expiry != null) {
                if (System.currentTimeMillis() > expiry) {
                    fallbackCache.remove(token);
                    return false;
                }
                return true; 
            }
            // If redis is down and it's not in our fallback, we must assume it's valid
            return false;
        }
    }
}
