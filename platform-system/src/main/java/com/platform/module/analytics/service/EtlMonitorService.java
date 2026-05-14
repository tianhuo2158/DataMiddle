package com.platform.module.analytics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.analytics.entity.EtlSyncLog;
import com.platform.module.analytics.entity.EtlTaskDetail;
import com.platform.module.analytics.mapper.EtlSyncLogMapper;
import com.platform.module.analytics.mapper.EtlTaskDetailMapper;
import com.platform.module.analytics.scheduler.DorisEtlScheduler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * ETL 监控 & 管理服务
 * <p>
 * 提供：
 * 1. 查询所有表同步状态
 * 2. 查询某表的步骤明细日志
 * 3. 手动触发单张表或全量同步
 * 4. 日志写入工具方法（供DorisEtlScheduler调用）
 */
@Slf4j
@Service
public class EtlMonitorService {

    @Autowired
    private EtlSyncLogMapper syncLogMapper;

    @Autowired
    private EtlTaskDetailMapper taskDetailMapper;

    @Lazy
    @Autowired(required = false)
    private DorisEtlScheduler etlScheduler;

    // ======================== 查询 ========================

    /**
     * 获取全部ODS表同步状态（最新一条）
     */
    public List<EtlSyncLog> getAllSyncStatus() {
        return syncLogMapper.selectList(
                new LambdaQueryWrapper<EtlSyncLog>().orderByAsc(EtlSyncLog::getTableName)
        );
    }

    /**
     * 查询某表最近N次同步历史
     */
    public List<EtlSyncLog> getSyncHistory(String tableName, int limit) {
        return syncLogMapper.selectList(
                new LambdaQueryWrapper<EtlSyncLog>()
                        .eq(EtlSyncLog::getTableName, tableName)
                        .orderByDesc(EtlSyncLog::getCreateTime)
                        .last("LIMIT " + limit)
        );
    }

    /**
     * 查询某次同步任务的步骤明细
     */
    public List<EtlTaskDetail> getTaskDetail(Long syncLogId) {
        return taskDetailMapper.selectList(
                new LambdaQueryWrapper<EtlTaskDetail>()
                        .eq(EtlTaskDetail::getSyncLogId, syncLogId)
                        .orderByAsc(EtlTaskDetail::getCreateTime)
        );
    }

    /**
     * 查询最近N条步骤日志（跨表，实时监控用）
     */
    public List<EtlTaskDetail> getRecentDetails(int limit) {
        return taskDetailMapper.selectList(
                new LambdaQueryWrapper<EtlTaskDetail>()
                        .orderByDesc(EtlTaskDetail::getCreateTime)
                        .last("LIMIT " + limit)
        );
    }

    /**
     * 获取同步概要统计
     */
    public Map<String, Object> getSyncSummary() {
        List<EtlSyncLog> all = getAllSyncStatus();
        long total = all.size();
        long success = all.stream().filter(l -> "SUCCESS".equals(l.getStatus())).count();
        long failed  = all.stream().filter(l -> "FAILED".equals(l.getStatus())).count();
        long running = all.stream().filter(l -> "RUNNING".equals(l.getStatus())).count();
        long pending = all.stream().filter(l -> "PENDING".equals(l.getStatus()) || "SKIPPED".equals(l.getStatus())).count();

        return Map.of(
                "total", total,
                "success", success,
                "failed", failed,
                "running", running,
                "pending", pending,
                "successRate", total > 0 ? Math.round(success * 100.0 / total) : 0
        );
    }

    // ======================== 手动触发 ========================

    /**
     * 手动触发全量同步（所有表）
     */
    public String triggerFullSync(String operator) {
        if (etlScheduler == null) {
            return "ETL Scheduler not available";
        }
        log.info("[ETL-Manual] Full sync triggered by: {}", operator);
        // 标记所有表为手动触发
        syncLogMapper.selectList(null).forEach(l ->
                syncLogMapper.markRunning(l.getTableName(), "MANUAL", operator)
        );
        // 异步执行，不阻塞HTTP请求
        new Thread(() -> {
            try { etlScheduler.syncProductToDoris(); } catch (Exception e) { log.warn("[ETL] product: {}", e.getMessage()); }
            try { etlScheduler.syncWarehouseToDoris(); } catch (Exception e) { log.warn("[ETL] warehouse: {}", e.getMessage()); }
            try { etlScheduler.syncStockToDoris(); } catch (Exception e) { log.warn("[ETL] stock: {}", e.getMessage()); }
            try { etlScheduler.syncOrdersToDoris(); } catch (Exception e) { log.warn("[ETL] orders: {}", e.getMessage()); }
            try { etlScheduler.syncPurchaseToDoris(); } catch (Exception e) { log.warn("[ETL] purchase: {}", e.getMessage()); }
            try { etlScheduler.syncMallOrderToDoris(); } catch (Exception e) { log.warn("[ETL] mallOrder: {}", e.getMessage()); }
            try { etlScheduler.syncMallMemberToDoris(); } catch (Exception e) { log.warn("[ETL] mallMember: {}", e.getMessage()); }
            try { etlScheduler.syncPresaleActivityToDoris(); } catch (Exception e) { log.warn("[ETL] presaleActivity: {}", e.getMessage()); }
            try { etlScheduler.syncPresaleOrderToDoris(); } catch (Exception e) { log.warn("[ETL] presaleOrder: {}", e.getMessage()); }
            try { etlScheduler.syncVirtualQuotaToDoris(); } catch (Exception e) { log.warn("[ETL] virtualQuota: {}", e.getMessage()); }
            try { etlScheduler.syncPointsRecordToDoris(); } catch (Exception e) { log.warn("[ETL] points: {}", e.getMessage()); }
            log.info("[ETL-Manual] Full sync completed");
        }, "etl-manual-full").start();
        return "Full sync started (async). Check status in a few minutes.";
    }

    /**
     * 手动触发单张表同步
     */
    public String triggerTableSync(String tableName, String operator) {
        if (etlScheduler == null) {
            return "ETL Scheduler not available";
        }
        syncLogMapper.markRunning(tableName, "MANUAL", operator);
        log.info("[ETL-Manual] Table sync triggered: {} by {}", tableName, operator);
        new Thread(() -> {
            try {
                switch (tableName) {
                    case "ods_tb_product"          -> etlScheduler.syncProductToDoris();
                    case "ods_tb_warehouse"        -> etlScheduler.syncWarehouseToDoris();
                    case "ods_tb_stock"            -> etlScheduler.syncStockToDoris();
                    case "ods_tb_sales_order"      -> etlScheduler.syncOrdersToDoris();
                    case "ods_tb_purchase_order"   -> etlScheduler.syncPurchaseToDoris();
                    case "ods_mall_order"          -> etlScheduler.syncMallOrderToDoris();
                    case "ods_mall_member"         -> etlScheduler.syncMallMemberToDoris();
                    case "ods_tb_presale_activity" -> etlScheduler.syncPresaleActivityToDoris();
                    case "ods_tb_presale_order"    -> etlScheduler.syncPresaleOrderToDoris();
                    case "ods_tb_virtual_quota"    -> etlScheduler.syncVirtualQuotaToDoris();
                    case "ods_tb_points_record"    -> etlScheduler.syncPointsRecordToDoris();
                    default -> log.warn("[ETL] Unknown table: {}", tableName);
                }
            } catch (Exception e) {
                log.error("[ETL-Manual] Sync {} failed: {}", tableName, e.getMessage());
                syncLogMapper.markFailed(tableName, e.getMessage(), 0);
            }
        }, "etl-manual-" + tableName).start();
        return "Sync started for: " + tableName;
    }

    // ======================== 日志写入工具（供Scheduler调用）========================

    /**
     * 记录步骤日志
     */
    public void addDetail(Long syncLogId, String tableName, String step, String message, String level) {
        EtlTaskDetail detail = new EtlTaskDetail();
        detail.setSyncLogId(syncLogId);
        detail.setTableName(tableName);
        detail.setStep(step);
        detail.setMessage(message != null && message.length() > 990 ? message.substring(0, 990) : message);
        detail.setLevel(level);
        detail.setCreateTime(LocalDateTime.now());
        try {
            taskDetailMapper.insert(detail);
        } catch (Exception e) {
            log.debug("[ETL] addDetail failed: {}", e.getMessage());
        }
    }

    /** 标记开始 */
    public void markRunning(String tableName, String triggerType, String triggeredBy) {
        syncLogMapper.markRunning(tableName, triggerType, triggeredBy);
    }

    /** 标记成功 */
    public void markSuccess(String tableName, int sourceRows, int syncedRows, int failedRows, int durationMs) {
        syncLogMapper.markSuccess(tableName, sourceRows, syncedRows, failedRows, LocalDateTime.now(), durationMs);
    }

    /** 标记失败 */
    public void markFailed(String tableName, String errorMsg, int durationMs) {
        String msg = errorMsg != null && errorMsg.length() > 1990 ? errorMsg.substring(0, 1990) : errorMsg;
        syncLogMapper.markFailed(tableName, msg, durationMs);
    }

    /** 标记跳过 */
    public void markSkipped(String tableName) {
        syncLogMapper.markSkipped(tableName);
    }

    /** 获取某表上次成功同步时间（供调度器增量游标使用） */
    public java.time.LocalDateTime getLastSyncTime(String tableName) {
        return syncLogMapper.getLastSyncTime(tableName);
    }
}
