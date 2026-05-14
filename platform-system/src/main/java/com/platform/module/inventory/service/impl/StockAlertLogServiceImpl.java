package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.entity.StockAlertLog;
import com.platform.module.inventory.entity.StockAlertRule;
import com.platform.module.inventory.mapper.StockAlertLogMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.StockAlertLogService;
import com.platform.module.inventory.service.StockAlertRuleService;
import com.platform.module.inventory.service.StockAlertNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 库存预警日志ServiceImpl
 *
 * @author platform
 * @since 2026-02-12
 */
@Slf4j
@Service
public class StockAlertLogServiceImpl extends ServiceImpl<StockAlertLogMapper, StockAlertLog>
        implements StockAlertLogService {

    @Resource
    private StockAlertRuleService alertRuleService;

    @Resource
    private StockMapper stockMapper;

    @Lazy
    @Resource
    private StockAlertNotificationService notificationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int triggerAlertCheck() {
        log.info("Starting manual alert check");
        
        int alertCount = 0;
        List<StockAlertRule> enabledRules = alertRuleService.listEnabledRules();
        
        for (StockAlertRule rule : enabledRules) {
            try {
                alertCount += checkRuleAndCreateAlerts(rule);
            } catch (Exception e) {
                log.error("Error checking rule {}: {}", rule.getId(), e.getMessage(), e);
            }
        }
        
        log.info("Alert check completed, total alerts created: {}", alertCount);
        return alertCount;
    }

    /**
     * 检查单个规则并创建预警
     */
    private int checkRuleAndCreateAlerts(StockAlertRule rule) {
        int alertCount = 0;
        
        // 根据规则范围查询库存
        LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
        
        if ("WAREHOUSE".equals(rule.getScope()) && rule.getWarehouseId() != null) {
            wrapper.eq(Stock::getWarehouseId, rule.getWarehouseId());
        } else if ("PRODUCT".equals(rule.getScope()) && rule.getProductId() != null) {
            wrapper.eq(Stock::getProductId, rule.getProductId());
        }
        // GLOBAL scope: 不添加额外条件
        
        List<Stock> stocks = stockMapper.selectList(wrapper);
        
        for (Stock stock : stocks) {
            boolean shouldAlert = evaluateRule(rule, stock);
            if (shouldAlert) {
                StockAlertLog alertLog = createAlertLog(rule, stock);
                this.save(alertLog);
                
                // 发送通知
                if (rule.getNotifyChannels() != null && !rule.getNotifyChannels().isEmpty()) {
                    String[] receiverIds = rule.getNotifyReceivers() != null ? 
                            rule.getNotifyReceivers().split(",") : new String[]{};
                    List<Long> receivers = new ArrayList<>();
                    for (String id : receiverIds) {
                        try {
                            receivers.add(Long.parseLong(id.trim()));
                        } catch (NumberFormatException e) {
                            log.warn("Invalid receiver ID: {}", id);
                        }
                    }
                    notificationService.sendNotification(alertLog.getId(), rule.getNotifyChannels(), receivers);
                }
                
                alertCount++;
            }
        }
        
        return alertCount;
    }

    /**
     * 评估是否满足预警条件（使用min/max阈值区间判断）
     */
    private boolean evaluateRule(StockAlertRule rule, Stock stock) {
        BigDecimal actualValue = getActualValue(stock);
        BigDecimal minThreshold = rule.getMinThreshold();
        BigDecimal maxThreshold = rule.getMaxThreshold();
        
        if (actualValue == null) {
            return false;
        }
        
        // 根据规则类型判断是否触发预警
        switch (rule.getRuleType()) {
            case "LOW_STOCK":
                // 低库存：实际值 < 最小阈值
                return minThreshold != null && actualValue.compareTo(minThreshold) < 0;
            case "HIGH_STOCK":
                // 高库存：实际值 > 最大阈值
                return maxThreshold != null && actualValue.compareTo(maxThreshold) > 0;
            case "OBSOLETE":
            case "EXPIRING":
                // 滞销/过期：实际值超出安全范围（在区间外）
                boolean belowMin = minThreshold != null && actualValue.compareTo(minThreshold) < 0;
                boolean aboveMax = maxThreshold != null && actualValue.compareTo(maxThreshold) > 0;
                return belowMin || aboveMax;
            default:
                return false;
        }
    }

    /**
     * 获取实际库存值（统一使用可用库存数量）
     */
    private BigDecimal getActualValue(Stock stock) {
        return BigDecimal.valueOf(stock.getAvailableQuantity());
    }

    /**
     * 创建预警日志
     */
    private StockAlertLog createAlertLog(StockAlertRule rule, Stock stock) {
        StockAlertLog log = new StockAlertLog();
        log.setRuleId(rule.getId());
        log.setRuleName(rule.getRuleName());
        log.setAlertType(rule.getRuleType());
        log.setAlertLevel(rule.getAlertLevel());
        log.setWarehouseId(stock.getWarehouseId());
        log.setWarehouseName("Warehouse " + stock.getWarehouseId());
        log.setProductId(stock.getProductId());
        log.setProductName("Product " + stock.getProductId());
        log.setCurrentStock(stock.getAvailableQuantity());
        log.setSafetyStock(100); // 简化处理
        
        BigDecimal actualValue = getActualValue(stock);
        log.setActualValue(actualValue);
        
        // 使用minThreshold或maxThreshold作为阈值（根据规则类型）
        BigDecimal thresholdValue = null;
        if ("LOW_STOCK".equals(rule.getRuleType()) && rule.getMinThreshold() != null) {
            thresholdValue = rule.getMinThreshold();
        } else if ("HIGH_STOCK".equals(rule.getRuleType()) && rule.getMaxThreshold() != null) {
            thresholdValue = rule.getMaxThreshold();
        }
        
        log.setThresholdValue(thresholdValue);
        
        if (actualValue != null && thresholdValue != null) {
            BigDecimal deviation = actualValue.subtract(thresholdValue);
            log.setDeviationValue(deviation);
            
            if (thresholdValue.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal percent = deviation.divide(thresholdValue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                log.setDeviationPercent(percent);
            }
        }
        
        log.setAlertTime(LocalDateTime.now());
        log.setAlertMessage(String.format("Alert triggered for product %d in warehouse %d: %s (current=%s, min=%s, max=%s)",
                stock.getProductId(), stock.getWarehouseId(),
                rule.getRuleType(), actualValue,
                rule.getMinThreshold(), rule.getMaxThreshold()));
        log.setStatus("PENDING");
        
        return log;
    }

    @Override
    public IPage<StockAlertLog> listAlertLogs(Page<StockAlertLog> page, String alertType, String alertLevel,
                                               String status, Long warehouseId, Long productId) {
        LambdaQueryWrapper<StockAlertLog> wrapper = new LambdaQueryWrapper<>();
        
        if (alertType != null && !alertType.isEmpty()) {
            wrapper.eq(StockAlertLog::getAlertType, alertType);
        }
        if (alertLevel != null && !alertLevel.isEmpty()) {
            wrapper.eq(StockAlertLog::getAlertLevel, alertLevel);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(StockAlertLog::getStatus, status);
        }
        if (warehouseId != null) {
            wrapper.eq(StockAlertLog::getWarehouseId, warehouseId);
        }
        if (productId != null) {
            wrapper.eq(StockAlertLog::getProductId, productId);
        }
        
        wrapper.orderByDesc(StockAlertLog::getAlertTime);
        
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmAlert(Long id, Long confirmedBy) {
        log.info("Confirming alert {}", id);
        
        StockAlertLog alertLog = this.getById(id);
        if (alertLog == null) {
            log.error("Alert log not found: {}", id);
            return false;
        }
        
        alertLog.setConfirmedBy(confirmedBy);
        alertLog.setConfirmedTime(LocalDateTime.now());
        alertLog.setStatus("CONFIRMED");
        
        return this.updateById(alertLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleAlert(Long id, Long handledBy, String handleMethod, String handleResult) {
        log.info("Handling alert {}", id);
        
        StockAlertLog alertLog = this.getById(id);
        if (alertLog == null) {
            log.error("Alert log not found: {}", id);
            return false;
        }
        
        alertLog.setHandledBy(handledBy);
        alertLog.setHandledTime(LocalDateTime.now());
        alertLog.setHandleMethod(handleMethod);
        alertLog.setHandleResult(handleResult);
        alertLog.setStatus("PROCESSING");
        
        return this.updateById(alertLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean closeAlert(Long id, Long closedBy, String closeReason) {
        log.info("Closing alert {}", id);
        
        StockAlertLog alertLog = this.getById(id);
        if (alertLog == null) {
            log.error("Alert log not found: {}", id);
            return false;
        }
        
        alertLog.setClosedBy(closedBy);
        alertLog.setClosedTime(LocalDateTime.now());
        alertLog.setCloseReason(closeReason);
        alertLog.setStatus("RESOLVED");
        
        return this.updateById(alertLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchIgnoreAlerts(List<Long> ids, Long closedBy) {
        log.info("Batch ignoring {} alerts", ids.size());
        
        int count = 0;
        for (Long id : ids) {
            if (closeAlert(id, closedBy, "Batch ignored")) {
                count++;
            }
        }
        
        return count;
    }

    @Override
    public Map<String, Object> getAlertStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总数
        long total = this.count();
        stats.put("total", total);
        
        // 按状态统计
        LambdaQueryWrapper<StockAlertLog> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(StockAlertLog::getStatus, "PENDING");
        long pending = this.count(pendingWrapper);
        stats.put("pending", pending);
        
        LambdaQueryWrapper<StockAlertLog> confirmedWrapper = new LambdaQueryWrapper<>();
        confirmedWrapper.eq(StockAlertLog::getStatus, "CONFIRMED");
        long confirmed = this.count(confirmedWrapper);
        stats.put("confirmed", confirmed);
        
        LambdaQueryWrapper<StockAlertLog> processingWrapper = new LambdaQueryWrapper<>();
        processingWrapper.eq(StockAlertLog::getStatus, "PROCESSING");
        long processing = this.count(processingWrapper);
        stats.put("processing", processing);
        
        LambdaQueryWrapper<StockAlertLog> resolvedWrapper = new LambdaQueryWrapper<>();
        resolvedWrapper.eq(StockAlertLog::getStatus, "RESOLVED");
        long resolved = this.count(resolvedWrapper);
        stats.put("resolved", resolved);
        
        // 今日新增
        LambdaQueryWrapper<StockAlertLog> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(StockAlertLog::getAlertTime, LocalDateTime.now().withHour(0).withMinute(0).withSecond(0));
        long todayCount = this.count(todayWrapper);
        stats.put("today", todayCount);
        
        return stats;
    }

    @Override
    public List<StockAlertLog> getProductAlertHistory(Long productId, Integer limit) {
        LambdaQueryWrapper<StockAlertLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockAlertLog::getProductId, productId);
        wrapper.orderByDesc(StockAlertLog::getAlertTime);
        wrapper.last("LIMIT " + (limit != null ? limit : 10));
        
        return this.list(wrapper);
    }
}
