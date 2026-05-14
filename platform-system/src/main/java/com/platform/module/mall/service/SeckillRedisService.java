package com.platform.module.mall.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Seckill Redis Service
 * Handles atomic stock operations via Lua scripts to prevent overselling.
 *
 * Key format:
 *   seckill:stock:{activityId}:{productId}   -> remaining stock (counter)
 *   seckill:user:{activityId}:{productId}:{userId} -> user purchased count
 */
@Slf4j
@Service
public class SeckillRedisService {

    private static final String KEY_STOCK  = "seckill:stock:%d:%d";
    private static final String KEY_USER   = "seckill:user:%d:%d:%d";

    /** User purchase count TTL: 2 hours (covers most seckill windows) */
    private static final long USER_TTL_SECONDS = 7200L;

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    private DefaultRedisScript<Long> deductScript;
    private DefaultRedisScript<Long> rollbackScript;

    @PostConstruct
    public void init() {
        deductScript = new DefaultRedisScript<>();
        deductScript.setScriptSource(new ResourceScriptSource(
                new ClassPathResource("lua/seckill_deduct.lua")));
        deductScript.setResultType(Long.class);

        rollbackScript = new DefaultRedisScript<>();
        rollbackScript.setScriptSource(new ResourceScriptSource(
                new ClassPathResource("lua/seckill_rollback.lua")));
        rollbackScript.setResultType(Long.class);

        log.info("[SeckillRedis] Lua scripts loaded");
    }

    // -------------------------------------------------------------------------
    // Stock initialization (called when activity status -> ACTIVE)
    // -------------------------------------------------------------------------

    /**
     * Initialize Redis stock for a seckill product.
     * Uses SET NX (set-if-not-exist) to prevent concurrent activate calls
     * from resetting an already-initialized (and possibly partially-consumed) counter.
     *
     * If the key already exists (e.g., another thread just initialized it),
     * this call is a no-op — the existing value is preserved.
     * Call forceInitStock() only for admin-triggered manual resets.
     *
     * @param activityId    seckill activity id
     * @param productId     product id
     * @param stock         initial stock value
     * @param ttlSeconds    key TTL (set to activity end time + buffer)
     * @return true if initialized, false if key already existed (skipped)
     */
    public boolean initStock(Long activityId, Long productId, int stock, long ttlSeconds) {
        if (stringRedisTemplate == null) { log.warn("[SeckillRedis] Redis not available, skip initStock"); return false; }
        String key = stockKey(activityId, productId);
        Boolean set = stringRedisTemplate.opsForValue().setIfAbsent(key, String.valueOf(stock),
                Duration.ofSeconds(ttlSeconds));
        boolean initialized = Boolean.TRUE.equals(set);
        if (initialized) {
            log.info("[SeckillRedis] Stock initialized: key={}, stock={}, ttl={}s",
                    key, stock, ttlSeconds);
        } else {
            log.info("[SeckillRedis] Stock key already exists, skipped init: key={}", key);
        }
        return initialized;
    }

    /**
     * Force-overwrite Redis stock (admin manual reset only).
     * Use with caution — overwrites any in-progress counter.
     */
    public void forceInitStock(Long activityId, Long productId, int stock, long ttlSeconds) {
        if (stringRedisTemplate == null) { log.warn("[SeckillRedis] Redis not available, skip forceInitStock"); return; }
        String key = stockKey(activityId, productId);
        stringRedisTemplate.opsForValue().set(key, String.valueOf(stock),
                Duration.ofSeconds(ttlSeconds));
        log.warn("[SeckillRedis] Stock FORCE-reset: key={}, stock={}, ttl={}s",
                key, stock, ttlSeconds);
    }

    /**
     * Remove Redis stock key (called when activity ends or is deleted).
     */
    public void clearStock(Long activityId, Long productId) {
        if (stringRedisTemplate == null) return;
        stringRedisTemplate.delete(stockKey(activityId, productId));
    }

    // -------------------------------------------------------------------------
    // Atomic deduct (Lua script, prevents overselling)
    // -------------------------------------------------------------------------

    /**
     * Atomically deduct stock via Lua script.
     *
     * @param activityId   seckill activity id
     * @param productId    product id
     * @param userId       buyer user id
     * @param quantity     quantity to purchase
     * @param limitPerUser max per-user purchase limit (0 = unlimited)
     * @return DeductResult indicating success or specific failure reason
     */
    public DeductResult deductStock(Long activityId, Long productId,
                                     Long userId, int quantity, int limitPerUser) {
        if (stringRedisTemplate == null) { log.warn("[SeckillRedis] Redis not available"); return DeductResult.NOT_INITIALIZED; }
        String sKey = stockKey(activityId, productId);
        String uKey = userKey(activityId, productId, userId);

        List<String> keys = Arrays.asList(sKey, uKey);
        Long result = stringRedisTemplate.execute(deductScript, keys,
                String.valueOf(quantity),
                String.valueOf(limitPerUser),
                String.valueOf(USER_TTL_SECONDS));

        if (result == null) {
            log.error("[SeckillRedis] Lua script returned null for keys={}", keys);
            return DeductResult.SYSTEM_ERROR;
        }

        return switch (result.intValue()) {
            case 1  -> DeductResult.SUCCESS;
            case -1 -> DeductResult.NOT_INITIALIZED;
            case -2 -> DeductResult.STOCK_INSUFFICIENT;
            case -3 -> DeductResult.USER_LIMIT_EXCEEDED;
            default -> DeductResult.SYSTEM_ERROR;
        };
    }

    /**
     * Rollback previously deducted stock (called on DB failure or order cancel).
     */
    public void rollbackStock(Long activityId, Long productId, Long userId, int quantity) {
        if (stringRedisTemplate == null) return;
        String sKey = stockKey(activityId, productId);
        String uKey = userKey(activityId, productId, userId);

        List<String> keys = Arrays.asList(sKey, uKey);
        stringRedisTemplate.execute(rollbackScript, keys, String.valueOf(quantity));
        log.info("[SeckillRedis] Stock rolled back: activityId={}, productId={}, userId={}, qty={}",
                activityId, productId, userId, quantity);
    }

    // -------------------------------------------------------------------------
    // Query helpers
    // -------------------------------------------------------------------------

    /**
     * Get current Redis stock (for display purposes only, not for deduct logic).
     * Returns -1 if key not found (not initialized).
     */
    public int getStock(Long activityId, Long productId) {
        if (stringRedisTemplate == null) return -1;
        String val = stringRedisTemplate.opsForValue().get(stockKey(activityId, productId));
        if (val == null) return -1;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Get user purchased count for a specific activity product.
     */
    public int getUserBought(Long activityId, Long productId, Long userId) {
        if (stringRedisTemplate == null) return 0;
        String val = stringRedisTemplate.opsForValue().get(userKey(activityId, productId, userId));
        if (val == null) return 0;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // -------------------------------------------------------------------------
    // Key builders
    // -------------------------------------------------------------------------

    public String stockKey(Long activityId, Long productId) {
        return String.format(KEY_STOCK, activityId, productId);
    }

    private String userKey(Long activityId, Long productId, Long userId) {
        return String.format(KEY_USER, activityId, productId, userId);
    }

    // -------------------------------------------------------------------------
    // Result enum
    // -------------------------------------------------------------------------

    public enum DeductResult {
        SUCCESS,
        NOT_INITIALIZED,     // Redis key missing (fallback to DB-only mode)
        STOCK_INSUFFICIENT,  // No stock left
        USER_LIMIT_EXCEEDED, // User purchase limit reached
        SYSTEM_ERROR         // Unexpected error
    }
}
