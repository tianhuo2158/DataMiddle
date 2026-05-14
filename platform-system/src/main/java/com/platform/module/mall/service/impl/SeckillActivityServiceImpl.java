package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.ActivityProduct;
import com.platform.module.mall.entity.SeckillActivity;
import com.platform.module.mall.mapper.SeckillActivityMapper;
import com.platform.module.mall.service.ActivityProductService;
import com.platform.module.mall.service.SeckillActivityService;
import com.platform.module.mall.service.SeckillRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
public class SeckillActivityServiceImpl extends ServiceImpl<SeckillActivityMapper, SeckillActivity>
        implements SeckillActivityService {

    @Autowired
    private SeckillRedisService seckillRedisService;

    @Autowired
    private ActivityProductService activityProductService;

    // ------------------------------------------------------------------
    // Query
    // ------------------------------------------------------------------

    @Override
    public List<SeckillActivity> getActiveSeckills() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<SeckillActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeckillActivity::getStatus, "ACTIVE")
               .le(SeckillActivity::getSeckillStartTime, now)
               .ge(SeckillActivity::getSeckillEndTime, now)
               .orderByAsc(SeckillActivity::getSortOrder);
        return list(wrapper);
    }

    @Override
    public List<SeckillActivity> getUpcomingSeckills() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next24h = now.plusHours(24);
        LambdaQueryWrapper<SeckillActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeckillActivity::getStatus, "UPCOMING")
               .gt(SeckillActivity::getSeckillStartTime, now)
               .lt(SeckillActivity::getSeckillStartTime, next24h)
               .orderByAsc(SeckillActivity::getSeckillStartTime);
        return list(wrapper);
    }

    @Override
    public IPage<SeckillActivity> pageSeckills(int pageNum, int pageSize) {
        LambdaQueryWrapper<SeckillActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SeckillActivity::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    // ------------------------------------------------------------------
    // Create / Update
    // ------------------------------------------------------------------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SeckillActivity createSeckill(SeckillActivity seckill) {
        if (seckill.getStatus() == null) {
            LocalDateTime now = LocalDateTime.now();
            if (seckill.getSeckillStartTime() != null && seckill.getSeckillStartTime().isAfter(now)) {
                seckill.setStatus("UPCOMING");
            } else {
                seckill.setStatus("ACTIVE");
            }
        }
        if (seckill.getSortOrder() == null) {
            seckill.setSortOrder(0);
        }
        save(seckill);

        // If immediately active, init Redis stock
        if ("ACTIVE".equals(seckill.getStatus())) {
            initRedisStock(seckill);
        }

        return seckill;
    }

    // ------------------------------------------------------------------
    // Activate / End
    // ------------------------------------------------------------------

    /**
     * Activate a seckill activity: status UPCOMING -> ACTIVE,
     * and initialize Redis stock counters for all its products.
     *
     * NOTE: DB status update and Redis init are intentionally separated.
     * Redis failure must NOT roll back the DB status change — the activity
     * is still valid and deductStock() has a DB-only fallback path.
     */
    @Override
    public void activateSeckill(Long id) {
        // Step 1: Update DB status (own transaction, must succeed)
        doActivateStatus(id);

        // Step 2: Init Redis stock (best-effort, failure is non-fatal)
        SeckillActivity activity = getById(id);
        if (activity != null) {
            try {
                initRedisStock(activity);
            } catch (Exception e) {
                log.warn("[Seckill] Redis init failed for activityId={}, DB-only fallback active. Error: {}",
                        id, e.getMessage());
            }
        }

        log.info("[Seckill] Activated: id={}", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void doActivateStatus(Long id) {
        SeckillActivity activity = getById(id);
        if (activity == null) {
            throw new RuntimeException("Seckill activity not found: " + id);
        }
        SeckillActivity update = new SeckillActivity();
        update.setId(id);
        update.setStatus("ACTIVE");
        updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endSeckill(Long id) {
        SeckillActivity activity = getById(id);
        if (activity == null) return;

        SeckillActivity update = new SeckillActivity();
        update.setId(id);
        update.setStatus("ENDED");
        updateById(update);

        // Clear Redis stock keys to free memory
        List<ActivityProduct> products = activityProductService.getByActivityId(id);
        for (ActivityProduct ap : products) {
            seckillRedisService.clearStock(id, ap.getProductId());
        }

        log.info("[Seckill] Ended: id={}, cleared {} product stock keys", id, products.size());
    }

    // ------------------------------------------------------------------
    // Redis stock initialization helper
    // ------------------------------------------------------------------

    /**
     * Initialize Redis stock counters for all products of an activity.
     * TTL is set to (activity end time - now) + 10 minutes buffer.
     */
    private void initRedisStock(SeckillActivity activity) {
        List<ActivityProduct> products = activityProductService.getByActivityId(activity.getId());
        if (products.isEmpty()) {
            log.warn("[SeckillRedis] No products found for activityId={}", activity.getId());
            return;
        }

        long ttlSeconds = calcTtlSeconds(activity);

        for (ActivityProduct ap : products) {
            if (ap.getActivityStock() != null && ap.getActivityStock() > 0) {
                int remaining = Math.max(ap.getActivityStock() - (ap.getSoldCount() != null ? ap.getSoldCount() : 0), 0);
                boolean inited = seckillRedisService.initStock(activity.getId(), ap.getProductId(), remaining, ttlSeconds);
                if (!inited) {
                    log.info("[SeckillRedis] Key already existed for productId={}, skipped (concurrent activate guard)", ap.getProductId());
                }
            }
            // Products with activityStock == 0 (unlimited) are not cached in Redis;
            // they skip Layer 1 and only use the DB path.
        }

        log.info("[SeckillRedis] Initialized {} product(s) for activityId={}, ttl={}s",
                products.size(), activity.getId(), ttlSeconds);
    }

    private long calcTtlSeconds(SeckillActivity activity) {
        if (activity.getSeckillEndTime() == null) {
            return 7200L; // default 2 hours
        }
        long endEpoch = activity.getSeckillEndTime().toEpochSecond(ZoneOffset.of("+8"));
        long nowEpoch = LocalDateTime.now().toEpochSecond(ZoneOffset.of("+8"));
        long ttl = endEpoch - nowEpoch + 600; // +10 min buffer
        return Math.max(ttl, 60L); // minimum 60 seconds
    }
}
