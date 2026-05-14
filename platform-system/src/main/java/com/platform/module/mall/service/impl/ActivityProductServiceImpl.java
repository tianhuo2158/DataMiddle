package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.ActivityProduct;
import com.platform.module.mall.entity.SeckillOrder;
import com.platform.module.mall.mapper.ActivityProductMapper;
import com.platform.module.mall.mapper.SeckillOrderMapper;
import com.platform.module.mall.service.ActivityProductService;
import com.platform.module.mall.service.SeckillRedisService;
import com.platform.module.mall.service.SeckillRedisService.DeductResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class ActivityProductServiceImpl extends ServiceImpl<ActivityProductMapper, ActivityProduct>
        implements ActivityProductService {

    @Autowired
    private SeckillRedisService seckillRedisService;

    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Override
    @Transactional
    public void batchAddProducts(Long activityId, List<ActivityProduct> products) {
        LambdaQueryWrapper<ActivityProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityProduct::getActivityId, activityId);
        remove(wrapper);
        products.forEach(p -> {
            p.setActivityId(activityId);
            if (p.getSoldCount() == null) p.setSoldCount(0);
            if (p.getSortOrder() == null) p.setSortOrder(0);
        });
        if (!products.isEmpty()) {
            saveBatch(products);
        }
    }

    @Override
    public List<ActivityProduct> getByActivityId(Long activityId) {
        LambdaQueryWrapper<ActivityProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityProduct::getActivityId, activityId)
               .orderByAsc(ActivityProduct::getSortOrder);
        return list(wrapper);
    }

    @Override
    public void removeProduct(Long activityId, Long productId) {
        LambdaQueryWrapper<ActivityProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityProduct::getActivityId, activityId)
               .eq(ActivityProduct::getProductId, productId);
        remove(wrapper);
    }

    /**
     * Deduct seckill stock with double-layer oversell prevention:
     *
     * Layer 1 (Redis Lua): Atomic decrement — blocks the vast majority of
     *   concurrent requests in memory before touching the DB.
     *   Falls back to DB-only mode when Redis key is not initialized.
     *
     * Layer 2 (MySQL optimistic lock): Conditional UPDATE with
     *   `sold_count + qty <= activity_stock` guard — prevents overselling
     *   even if Redis is unavailable or cache is stale.
     *
     * @param activityId    seckill activity id
     * @param productId     product id
     * @param userId        buyer user id (for per-user limit check in Redis)
     * @param quantity      quantity to purchase
     * @return true on success
     * @throws RuntimeException on stock insufficient or limit exceeded
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductStock(Long activityId, Long productId, Long userId, int quantity) {

        // -- Fetch activity product record (use last("LIMIT 1") to guard against duplicate rows) --
        LambdaQueryWrapper<ActivityProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityProduct::getActivityId, activityId)
               .eq(ActivityProduct::getProductId, productId)
               .orderByAsc(ActivityProduct::getId)
               .last("LIMIT 1");
        ActivityProduct ap = getOne(wrapper);
        if (ap == null) {
            throw new RuntimeException("Activity product not found");
        }

        int limitPerUser = ap.getLimitPerUser() != null ? ap.getLimitPerUser() : 0;
        boolean stockLimited = ap.getActivityStock() != null && ap.getActivityStock() > 0;

        // ======================================================================
        // Layer 1: Redis Lua atomic deduct (best-effort; falls back to DB on error)
        // ======================================================================
        boolean redisDeducted = false;

        if (stockLimited) {
            DeductResult result;
            try {
                result = seckillRedisService.deductStock(
                        activityId, productId, userId, quantity, limitPerUser);
            } catch (Exception redisEx) {
                // Redis is unavailable — skip Layer 1 entirely, use DB-only path
                log.warn("[SeckillDeduct] Redis unavailable ({}), falling back to DB-only mode. " +
                        "activityId={}, productId={}", redisEx.getMessage(), activityId, productId);
                result = DeductResult.NOT_INITIALIZED;
            }

            switch (result) {
                case SUCCESS:
                    redisDeducted = true;
                    break;
                case STOCK_INSUFFICIENT:
                    throw new RuntimeException("Seckill item is sold out");
                case USER_LIMIT_EXCEEDED:
                    throw new RuntimeException("Purchase limit exceeded: max " + limitPerUser + " per user");
                case NOT_INITIALIZED:
                    // Redis not ready — fall back to DB-only mode.
                    // Must enforce per-user limit at DB layer since Redis is unavailable.
                    if (limitPerUser > 0) {
                        int alreadyBought = seckillOrderMapper.sumUserPurchased(activityId, productId, userId);
                        if (alreadyBought + quantity > limitPerUser) {
                            throw new RuntimeException("Purchase limit exceeded: max " + limitPerUser + " per user (DB check)");
                        }
                    }
                    log.warn("[SeckillDeduct] Redis key not found or unavailable, falling back to DB-only mode. " +
                            "activityId={}, productId={}", activityId, productId);
                    break;
                default:
                    log.warn("[SeckillDeduct] Redis error result={}, falling back to DB. activityId={}, productId={}",
                            result, activityId, productId);
                    break;
            }
        }

        // ======================================================================
        // Layer 2: MySQL optimistic lock UPDATE
        // Condition: sold_count + quantity <= activity_stock  (0 = unlimited)
        // ======================================================================
        try {
            boolean dbUpdated = updateDbStock(ap, quantity, stockLimited);
            if (!dbUpdated) {
                // DB rejected: stock exhausted or concurrent conflict
                if (redisDeducted) {
                    // Rollback Redis since DB failed (best-effort)
                    try {
                        seckillRedisService.rollbackStock(activityId, productId, userId, quantity);
                    } catch (Exception re) {
                        log.warn("[SeckillDeduct] Redis rollback failed (Redis may be down): {}", re.getMessage());
                    }
                }
                throw new RuntimeException("Seckill item is sold out");
            }

            // Record purchase in DB for per-user limit enforcement (covers Redis-down scenario)
            SeckillOrder record = new SeckillOrder();
            record.setActivityId(activityId);
            record.setProductId(productId);
            record.setUserId(userId);
            record.setQuantity(quantity);
            seckillOrderMapper.insert(record);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            if (redisDeducted) {
                try {
                    seckillRedisService.rollbackStock(activityId, productId, userId, quantity);
                } catch (Exception re) {
                    log.warn("[SeckillDeduct] Redis rollback failed: {}", re.getMessage());
                }
            }
            log.error("[SeckillDeduct] DB update failed. activityId={}, productId={}", activityId, productId, e);
            throw new RuntimeException("Order failed, please retry");
        }

        return true;
    }

    /**
     * Rollback stock after order cancellation or payment timeout.
     */
    @Override
    @Transactional
    public void rollbackStock(Long activityId, Long productId, Long userId, int quantity) {
        // Rollback Redis (best-effort)
        try {
            seckillRedisService.rollbackStock(activityId, productId, userId, quantity);
        } catch (Exception e) {
            log.warn("[SeckillRollback] Redis unavailable during rollback: {}", e.getMessage());
        }

        // Rollback DB sold_count
        LambdaUpdateWrapper<ActivityProduct> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ActivityProduct::getActivityId, activityId)
               .eq(ActivityProduct::getProductId, productId)
               .setSql("sold_count = GREATEST(sold_count - " + quantity + ", 0)");
        update(wrapper);

        log.info("[SeckillDeduct] Stock rolled back. activityId={}, productId={}, qty={}",
                activityId, productId, quantity);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * MySQL optimistic lock: atomically increment sold_count only when
     * remaining stock is sufficient.
     */
    private boolean updateDbStock(ActivityProduct ap, int quantity, boolean stockLimited) {
        LambdaUpdateWrapper<ActivityProduct> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ActivityProduct::getId, ap.getId());

        if (stockLimited) {
            // Guard: sold_count + quantity <= activity_stock
            wrapper.apply("sold_count + {0} <= activity_stock", quantity);
        }

        wrapper.setSql("sold_count = sold_count + " + quantity);
        int rows = baseMapper.update(null, wrapper);
        return rows > 0;
    }
}
