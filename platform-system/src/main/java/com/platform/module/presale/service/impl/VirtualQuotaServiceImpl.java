package com.platform.module.presale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.presale.entity.PresaleActivity;
import com.platform.module.presale.entity.QuotaDeductLog;
import com.platform.module.presale.entity.VirtualWarehouseQuota;
import com.platform.module.presale.mapper.PresaleActivityMapper;
import com.platform.module.presale.mapper.QuotaDeductLogMapper;
import com.platform.module.presale.mapper.VirtualWarehouseQuotaMapper;
import com.platform.module.presale.service.VirtualQuotaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class VirtualQuotaServiceImpl implements VirtualQuotaService {

    private static final String QUOTA_KEY_PREFIX = "virtual_quota:";

    @Autowired
    private VirtualWarehouseQuotaMapper quotaMapper;

    @Autowired
    private QuotaDeductLogMapper deductLogMapper;

    @Autowired
    private PresaleActivityMapper activityMapper;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private String buildKey(Long warehouseId, Long productId, Long activityId) {
        return QUOTA_KEY_PREFIX + warehouseId + ":" + productId + ":" + activityId;
    }

    @Override
    public void initQuota(Long warehouseId, Long productId, Long activityId, int totalQty) {
        // 1. 持久化到DB
        LambdaQueryWrapper<VirtualWarehouseQuota> wrapper = new LambdaQueryWrapper<VirtualWarehouseQuota>()
                .eq(VirtualWarehouseQuota::getWarehouseId, warehouseId)
                .eq(VirtualWarehouseQuota::getProductId, productId)
                .eq(VirtualWarehouseQuota::getActivityId, activityId);
        VirtualWarehouseQuota quota = quotaMapper.selectOne(wrapper);
        if (quota == null) {
            throw new RuntimeException("配额记录不存在，请先通过管理后台创建配额");
        }
        // 2. 同步到Redis
        if (redisTemplate != null) {
            String key = buildKey(warehouseId, productId, activityId);
            int available = totalQty - (quota.getReservedQty() != null ? quota.getReservedQty() : 0)
                    - (quota.getConfirmedQty() != null ? quota.getConfirmedQty() : 0);
            redisTemplate.opsForValue().set(key, available, 7, TimeUnit.DAYS);
            log.info("初始化Redis配额: key={}, available={}", key, available);
        }
    }

    @Override
    public boolean deductQuota(Long warehouseId, Long productId, Long activityId, int qty) {
        String key = buildKey(warehouseId, productId, activityId);
        // 第一层：Redis原子扣减（不可用时降级直接走DB）
        boolean redisOk = false;
        if (redisTemplate != null) {
            try {
                Long remaining = redisTemplate.opsForValue().decrement(key, qty);
                if (remaining == null || remaining < 0) {
                    // Redis显示库存不足，回滚并直接返回失败
                    if (remaining != null) redisTemplate.opsForValue().increment(key, qty);
                    log.warn("Redis配额不足: key={}, qty={}", key, qty);
                    return false;
                }
                redisOk = true;
            } catch (Exception redisEx) {
                log.warn("[QuotaDeduct] Redis unavailable ({}), falling back to DB-only.", redisEx.getMessage());
                // Redis不可用时降级，继续走DB乐观锁
            }
        }
        // 第二层：DB乐观锁扣减
        int rows = quotaMapper.reserveQuota(warehouseId, productId, activityId, qty);
        if (rows == 0) {
            // DB扣减失败，若Redis已扣需回滚
            if (redisOk) redisTemplate.opsForValue().increment(key, qty);
            log.warn("DB配额不足（乐观锁校验失败）: warehouseId={}, productId={}, activityId={}", warehouseId, productId, activityId);
            return false;
        }
        // 记录流水
        logDeductRecord(warehouseId, productId, activityId, "DEDUCT", -qty, -1, -1, null, "system", "预售下单扣减");
        return true;
    }

    @Override
    public void releaseQuota(Long warehouseId, Long productId, Long activityId, int qty) {
        // DB释放
        quotaMapper.releaseReserved(warehouseId, productId, activityId, qty);
        // Redis回补（不可用时忽略，对账任务会自动修正）
        if (redisTemplate != null) {
            try {
                String key = buildKey(warehouseId, productId, activityId);
                redisTemplate.opsForValue().increment(key, qty);
            } catch (Exception e) {
                log.warn("[QuotaRelease] Redis unavailable, skipped Redis increment. Will be fixed by reconcile task.");
            }
        }
        log.info("释放配额: warehouseId={}, productId={}, activityId={}, qty={}", warehouseId, productId, activityId, qty);
        logDeductRecord(warehouseId, productId, activityId, "RELEASE", qty, -1, -1, null, "system", "预售取消释放");
    }

    @Override
    public void confirmQuota(Long warehouseId, Long productId, Long activityId, int qty) {
        quotaMapper.confirmQuota(warehouseId, productId, activityId, qty);
        log.info("确认配额消费: warehouseId={}, productId={}, activityId={}, qty={}", warehouseId, productId, activityId, qty);
        logDeductRecord(warehouseId, productId, activityId, "CONFIRM", -qty, -1, -1, null, "system", "尾款支付确认消费");
    }

    @Override
    public void addQuota(Long warehouseId, Long productId, Long activityId, int addQty) {
        // 先按 activityId+warehouseId 定位 quota（productId 可能由客户端传错，以 DB 记录为准）
        LambdaQueryWrapper<VirtualWarehouseQuota> wrapper = new LambdaQueryWrapper<VirtualWarehouseQuota>()
                .eq(VirtualWarehouseQuota::getActivityId, activityId)
                .eq(warehouseId != null, VirtualWarehouseQuota::getWarehouseId, warehouseId)
                .eq(productId != null, VirtualWarehouseQuota::getProductId, productId)
                .eq(VirtualWarehouseQuota::getIsDeleted, 0)
                .last("LIMIT 1");
        VirtualWarehouseQuota quota = quotaMapper.selectOne(wrapper);
        if (quota == null) throw new RuntimeException("配额记录不存在");
        // 以 DB 中真实 warehouseId/productId 为准
        Long realWarehouseId = quota.getWarehouseId();
        Long realProductId   = quota.getProductId();
        quota.setTotalQuota(quota.getTotalQuota() + addQty);
        quotaMapper.updateById(quota);
        // 同步Redis（不可用时忽略，对账任务会修正）
        if (redisTemplate != null) {
            try {
                String key = buildKey(realWarehouseId, realProductId, activityId);
                redisTemplate.opsForValue().increment(key, addQty);
            } catch (Exception redisEx) {
                log.warn("[AddQuota] Redis unavailable, skipped Redis increment. Will be fixed by reconcile.");
            }
        }
        log.info("追加配额: warehouseId={}, productId={}, activityId={}, addQty={}", realWarehouseId, realProductId, activityId, addQty);
        logDeductRecord(realWarehouseId, realProductId, activityId, "ADD", addQty, -1, -1, null, "system", "运营追加配额");
    }

    @Override
    public int getAvailableQuota(Long warehouseId, Long productId, Long activityId) {
        // 优先读Redis（连接异常时降级DB）
        if (redisTemplate != null) {
            try {
                String key = buildKey(warehouseId, productId, activityId);
                Object val = redisTemplate.opsForValue().get(key);
                if (val != null) {
                    return Math.max(0, Integer.parseInt(val.toString()));
                }
            } catch (Exception redisEx) {
                log.warn("[GetAvailableQuota] Redis unavailable ({}), falling back to DB.", redisEx.getMessage());
            }
        }
        // 降级读DB
        LambdaQueryWrapper<VirtualWarehouseQuota> wrapper = new LambdaQueryWrapper<VirtualWarehouseQuota>()
                .eq(warehouseId != null, VirtualWarehouseQuota::getWarehouseId, warehouseId)
                .eq(productId != null, VirtualWarehouseQuota::getProductId, productId)
                .eq(VirtualWarehouseQuota::getActivityId, activityId);
        VirtualWarehouseQuota quota = quotaMapper.selectOne(wrapper);
        if (quota == null) return 0;
        return quota.getAvailableQuota();
    }

    @Override
    public void reconcileQuota() {
        LambdaQueryWrapper<VirtualWarehouseQuota> wrapper = new LambdaQueryWrapper<VirtualWarehouseQuota>()
                .gt(VirtualWarehouseQuota::getTotalQuota, 0);
        List<VirtualWarehouseQuota> quotas = quotaMapper.selectList(wrapper);
        int fixCount = 0;
        boolean redisAvailable = redisTemplate != null;
        for (VirtualWarehouseQuota quota : quotas) {
            int dbAvailable = quota.getAvailableQuota();
            if (redisAvailable) {
                try {
                    String key = buildKey(quota.getWarehouseId(), quota.getProductId(), quota.getActivityId());
                    Object redisVal = redisTemplate.opsForValue().get(key);
                    if (redisVal == null) {
                        redisTemplate.opsForValue().set(key, dbAvailable, 7, TimeUnit.DAYS);
                        fixCount++;
                    } else {
                        int redisCnt = Integer.parseInt(redisVal.toString());
                        int diff = Math.abs(redisCnt - dbAvailable);
                        if (diff > 5) {
                            log.warn("配额对账差异: key={}, redis={}, db={}, diff={}", key, redisCnt, dbAvailable, diff);
                            redisTemplate.opsForValue().set(key, dbAvailable, 7, TimeUnit.DAYS);
                            fixCount++;
                        }
                    }
                } catch (Exception redisEx) {
                    log.warn("[Reconcile] Redis unavailable for quota id={}: {}", quota.getId(), redisEx.getMessage());
                    redisAvailable = false; // 一次失败后不再尝试
                    fixCount++; // DB侧记为已检查
                }
            } else {
                // Redis不可用，仅做DB侧数据完整性验证（记录日志）
                log.info("[Reconcile-DB] quota id={} activityId={} available={}", quota.getId(), quota.getActivityId(), dbAvailable);
                fixCount++;
            }
        }
        log.info("配额对账完成, 共处理{}条（Redis可用: {}）", fixCount, redisAvailable);
    }

    @Override
    public IPage<VirtualWarehouseQuota> pageQuota(Page<VirtualWarehouseQuota> page, Long warehouseId, Long activityId) {
        LambdaQueryWrapper<VirtualWarehouseQuota> wrapper = new LambdaQueryWrapper<VirtualWarehouseQuota>()
                .eq(warehouseId != null, VirtualWarehouseQuota::getWarehouseId, warehouseId)
                .eq(activityId != null, VirtualWarehouseQuota::getActivityId, activityId)
                .orderByDesc(VirtualWarehouseQuota::getCreateTime);
        return quotaMapper.selectPage(page, wrapper);
    }

    @Override
    public List<VirtualWarehouseQuota> listByActivity(Long activityId) {
        return quotaMapper.selectList(new LambdaQueryWrapper<VirtualWarehouseQuota>()
                .eq(VirtualWarehouseQuota::getActivityId, activityId));
    }

    @Override
    public void logDeductRecord(Long warehouseId, Long productId, Long activityId,
                                 String opType, int changeQty, int beforeQty, int afterQty,
                                 String bizOrderNo, String operator, String remark) {
        try {
            QuotaDeductLog log = new QuotaDeductLog();
            log.setWarehouseId(warehouseId);
            log.setProductId(productId);
            log.setActivityId(activityId);
            log.setOpType(opType);
            log.setChangeQty(changeQty);
            log.setBeforeQty(beforeQty >= 0 ? beforeQty : null);
            log.setAfterQty(afterQty >= 0 ? afterQty : null);
            log.setBizOrderNo(bizOrderNo);
            log.setOperator(operator);
            log.setRemark(remark);
            deductLogMapper.insert(log);
        } catch (Exception e) {
            // 流水记录不影响主流程，仅打印日志
            log.warn("[QuotaLog] 记录流水失败: {}", e.getMessage());
        }
    }

    @Override
    public IPage<QuotaDeductLog> pageDeductLogs(Page<QuotaDeductLog> page,
                                                  Long warehouseId, Long productId,
                                                  Long activityId, String opType) {
        LambdaQueryWrapper<QuotaDeductLog> wrapper = new LambdaQueryWrapper<QuotaDeductLog>()
                .eq(warehouseId != null, QuotaDeductLog::getWarehouseId, warehouseId)
                .eq(productId != null, QuotaDeductLog::getProductId, productId)
                .eq(activityId != null, QuotaDeductLog::getActivityId, activityId)
                .eq(opType != null && !opType.isBlank(), QuotaDeductLog::getOpType, opType)
                .orderByDesc(QuotaDeductLog::getCreateTime);
        return deductLogMapper.selectPage(page, wrapper);
    }

    // ===== 扩展方法实现 =====

    @Override
    @Transactional
    public int batchAllocateQuota(Long activityId, Long warehouseId, List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) throw new RuntimeException("配额分配列表不能为空");
        int count = 0;
        for (Map<String, Object> item : items) {
            Long productId = ((Number) item.get("productId")).longValue();
            int totalQty = ((Number) item.get("totalQty")).intValue();

            // 检查是否已存在（幂等）
            VirtualWarehouseQuota existing = quotaMapper.selectOne(
                    new LambdaQueryWrapper<VirtualWarehouseQuota>()
                            .eq(VirtualWarehouseQuota::getActivityId, activityId)
                            .eq(VirtualWarehouseQuota::getWarehouseId, warehouseId)
                            .eq(VirtualWarehouseQuota::getProductId, productId)
                            .eq(VirtualWarehouseQuota::getIsDeleted, 0));
            if (existing != null) {
                // 已存在则更新 totalQuota
                existing.setTotalQuota(existing.getTotalQuota() + totalQty);
                quotaMapper.updateById(existing);
                log.info("[BatchAlloc] Updated quota: activityId={}, productId={}, addQty={}", activityId, productId, totalQty);
            } else {
                VirtualWarehouseQuota quota = new VirtualWarehouseQuota();
                quota.setActivityId(activityId);
                quota.setWarehouseId(warehouseId);
                quota.setProductId(productId);
                quota.setActivityType((String) item.getOrDefault("activityType", "PRESALE"));
                quota.setTotalQuota(totalQty);
                quota.setReservedQty(0);
                quota.setConfirmedQty(0);
                quota.setReleasedQty(0);
                quotaMapper.insert(quota);
                log.info("[BatchAlloc] Created quota: activityId={}, productId={}, totalQty={}", activityId, productId, totalQty);
            }
            // 同步Redis
            if (redisTemplate != null) {
                try {
                    String key = buildKey(warehouseId, productId, activityId);
                    redisTemplate.opsForValue().set(key, totalQty, 7, TimeUnit.DAYS);
                } catch (Exception e) {
                    log.warn("[BatchAlloc] Redis sync failed for productId={}: {}", productId, e.getMessage());
                }
            }
            count++;
        }
        log.info("[BatchAlloc] Completed: activityId={}, warehouseId={}, count={}", activityId, warehouseId, count);
        return count;
    }

    @Override
    @Transactional
    public void transferQuota(Long fromActivityId, Long toActivityId,
                              Long productId, Long warehouseId,
                              int transferQty, String operator) {
        // 查询来源配额
        VirtualWarehouseQuota fromQuota = quotaMapper.selectOne(
                new LambdaQueryWrapper<VirtualWarehouseQuota>()
                        .eq(VirtualWarehouseQuota::getActivityId, fromActivityId)
                        .eq(VirtualWarehouseQuota::getWarehouseId, warehouseId)
                        .eq(productId != null, VirtualWarehouseQuota::getProductId, productId)
                        .eq(VirtualWarehouseQuota::getIsDeleted, 0)
                        .last("LIMIT 1"));
        if (fromQuota == null) throw new RuntimeException("来源配额记录不存在");
        int fromAvail = fromQuota.getAvailableQuota();
        if (fromAvail < transferQty) {
            throw new RuntimeException("来源配额不足，可用: " + fromAvail + ", 申请转移: " + transferQty);
        }
        Long realProductId = fromQuota.getProductId();

        // 扣减来源
        fromQuota.setTotalQuota(fromQuota.getTotalQuota() - transferQty);
        quotaMapper.updateById(fromQuota);

        // 增加目标配额（不存在则创建）
        VirtualWarehouseQuota toQuota = quotaMapper.selectOne(
                new LambdaQueryWrapper<VirtualWarehouseQuota>()
                        .eq(VirtualWarehouseQuota::getActivityId, toActivityId)
                        .eq(VirtualWarehouseQuota::getWarehouseId, warehouseId)
                        .eq(VirtualWarehouseQuota::getProductId, realProductId)
                        .eq(VirtualWarehouseQuota::getIsDeleted, 0));
        if (toQuota == null) {
            toQuota = new VirtualWarehouseQuota();
            toQuota.setActivityId(toActivityId);
            toQuota.setWarehouseId(warehouseId);
            toQuota.setProductId(realProductId);
            toQuota.setActivityType(fromQuota.getActivityType());
            toQuota.setTotalQuota(transferQty);
            toQuota.setReservedQty(0);
            toQuota.setConfirmedQty(0);
            toQuota.setReleasedQty(0);
            quotaMapper.insert(toQuota);
        } else {
            toQuota.setTotalQuota(toQuota.getTotalQuota() + transferQty);
            quotaMapper.updateById(toQuota);
        }

        // 同步Redis
        if (redisTemplate != null) {
            try {
                // 减少来源Redis配额
                String fromKey = buildKey(warehouseId, realProductId, fromActivityId);
                redisTemplate.opsForValue().decrement(fromKey, transferQty);
                // 增加目标Redis配额
                String toKey = buildKey(warehouseId, realProductId, toActivityId);
                redisTemplate.opsForValue().increment(toKey, transferQty);
            } catch (Exception e) {
                log.warn("[TransferQuota] Redis sync failed: {}", e.getMessage());
            }
        }

        // 记录流水（来源）
        logDeductRecord(warehouseId, realProductId, fromActivityId, "TRANSFER_OUT",
                -transferQty, fromAvail, fromAvail - transferQty,
                "TO_ACT_" + toActivityId, operator, "配额转移到活动" + toActivityId);
        // 记录流水（目标）
        logDeductRecord(warehouseId, realProductId, toActivityId, "TRANSFER_IN",
                transferQty, -1, -1,
                "FROM_ACT_" + fromActivityId, operator, "从活动" + fromActivityId + "转入配额");

        log.info("[TransferQuota] {}→{}, productId={}, qty={}, operator={}",
                fromActivityId, toActivityId, realProductId, transferQty, operator);
    }

    @Override
    public List<Map<String, Object>> getAlertQuotas(int thresholdPercent) {
        List<VirtualWarehouseQuota> allQuotas = quotaMapper.selectList(
                new LambdaQueryWrapper<VirtualWarehouseQuota>()
                        .gt(VirtualWarehouseQuota::getTotalQuota, 0)
                        .eq(VirtualWarehouseQuota::getIsDeleted, 0));

        int threshold = thresholdPercent > 0 ? thresholdPercent : 10; // 默认10%
        List<Map<String, Object>> alerts = new ArrayList<>();
        for (VirtualWarehouseQuota q : allQuotas) {
            int total = q.getTotalQuota() != null ? q.getTotalQuota() : 0;
            int avail = q.getAvailableQuota();
            if (total <= 0) continue;
            int remainPercent = (int) ((double) avail / total * 100);
            if (remainPercent <= threshold) {
                Map<String, Object> alert = new LinkedHashMap<>();
                alert.put("quotaId", q.getId());
                alert.put("warehouseId", q.getWarehouseId());
                alert.put("productId", q.getProductId());
                alert.put("activityId", q.getActivityId());
                alert.put("totalQuota", total);
                alert.put("reservedQty", q.getReservedQty());
                alert.put("confirmedQty", q.getConfirmedQty());
                alert.put("availableQuota", avail);
                alert.put("remainPercent", remainPercent);
                // 告警级别
                String level = remainPercent <= 5 ? "EMERGENCY" : (remainPercent <= 10 ? "CRITICAL" : "WARN");
                alert.put("alertLevel", level);
                alert.put("message", "Product " + q.getProductId() + " quota remain " + remainPercent + "%");
                alerts.add(alert);
            }
        }
        // 按剩余百分比升序（最紧迫的在前）
        alerts.sort(Comparator.comparingInt(m -> (int) m.get("remainPercent")));
        log.info("[AlertQuotas] Found {} alert quotas (threshold={}%)", alerts.size(), threshold);
        return alerts;
    }

    @Override
    public Map<String, Object> getOversellMonitorDashboard() {
        // 查询所有活跃配额
        List<VirtualWarehouseQuota> allQuotas = quotaMapper.selectList(
                new LambdaQueryWrapper<VirtualWarehouseQuota>()
                        .eq(VirtualWarehouseQuota::getIsDeleted, 0));

        int totalRecords = allQuotas.size();
        int totalQuota = 0, totalUsed = 0, totalAvailable = 0;
        int criticalCount = 0, warnCount = 0, healthyCount = 0;
        List<Map<String, Object>> criticalItems = new ArrayList<>();

        for (VirtualWarehouseQuota q : allQuotas) {
            int t = q.getTotalQuota() != null ? q.getTotalQuota() : 0;
            int r = q.getReservedQty() != null ? q.getReservedQty() : 0;
            int c = q.getConfirmedQty() != null ? q.getConfirmedQty() : 0;
            int avail = Math.max(0, t - r - c);

            totalQuota += t;
            totalUsed += (r + c);
            totalAvailable += avail;

            if (t > 0) {
                int remainPct = (int) ((double) avail / t * 100);
                if (remainPct <= 5) {
                    criticalCount++;
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("activityId", q.getActivityId());
                    item.put("productId", q.getProductId());
                    item.put("warehouseId", q.getWarehouseId());
                    item.put("availableQuota", avail);
                    item.put("remainPercent", remainPct);
                    criticalItems.add(item);
                } else if (remainPct <= 20) {
                    warnCount++;
                } else {
                    healthyCount++;
                }
            }
        }

        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("totalQuotaRecords", totalRecords);
        dashboard.put("totalQuota", totalQuota);
        dashboard.put("totalUsed", totalUsed);
        dashboard.put("totalAvailable", totalAvailable);
        dashboard.put("overallUsageRate", totalQuota > 0 ?
                String.format("%.1f%%", (double) totalUsed / totalQuota * 100) : "0.0%");
        dashboard.put("criticalCount", criticalCount);
        dashboard.put("warnCount", warnCount);
        dashboard.put("healthyCount", healthyCount);
        dashboard.put("criticalItems", criticalItems);
        dashboard.put("oversellRisk", criticalCount > 0 ? "HIGH" : (warnCount > 0 ? "MEDIUM" : "LOW"));
        dashboard.put("checkedAt", java.time.LocalDateTime.now().toString());
        return dashboard;
    }

    @Override
    public int syncAllToRedis() {
        if (redisTemplate == null) {
            log.warn("[SyncAllToRedis] Redis is not available, skipped.");
            return 0;
        }
        List<VirtualWarehouseQuota> quotas = quotaMapper.selectList(
                new LambdaQueryWrapper<VirtualWarehouseQuota>()
                        .gt(VirtualWarehouseQuota::getTotalQuota, 0)
                        .eq(VirtualWarehouseQuota::getIsDeleted, 0));
        int syncCount = 0;
        for (VirtualWarehouseQuota q : quotas) {
            try {
                String key = buildKey(q.getWarehouseId(), q.getProductId(), q.getActivityId());
                int avail = q.getAvailableQuota();
                redisTemplate.opsForValue().set(key, avail, 7, TimeUnit.DAYS);
                syncCount++;
            } catch (Exception e) {
                log.warn("[SyncAllToRedis] Failed for quota id={}: {}", q.getId(), e.getMessage());
            }
        }
        log.info("[SyncAllToRedis] Synced {} quota records to Redis.", syncCount);
        return syncCount;
    }
}
