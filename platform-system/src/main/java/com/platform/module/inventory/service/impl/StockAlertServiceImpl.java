package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.dto.StockQueryDTO;
import com.platform.module.inventory.entity.StockAlert;
import com.platform.module.inventory.mapper.StockAlertMapper;
import com.platform.module.inventory.service.StockAlertService;
import com.platform.module.inventory.vo.StockAlertVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 库存预警服务实现类
 *
 * @author platform
 * @since 2026-01-14
 */
@Service
public class StockAlertServiceImpl extends ServiceImpl<StockAlertMapper, StockAlert> implements StockAlertService {

    private static final Logger log = LoggerFactory.getLogger(StockAlertServiceImpl.class);

    // ==================== 类型转换工具方法 ====================
    
    /**
     * 转换预警类型：Integer → String（用于数据库查询）
     */
    private String convertIntToAlertType(Integer type) {
        if (type == null) return null;
        switch (type) {
            case 1: return "LOW_STOCK";
            case 2: return "ZERO_STOCK";
            case 3: return "EXPIRING";
            case 4: return "EXPIRED";
            case 5: return "OVERAGED";
            default: return null;
        }
    }

    /**
     * 转换预警级别：Integer → String（用于数据库查询）
     */
    private String convertIntToAlertLevel(Integer level) {
        if (level == null) return null;
        switch (level) {
            case 1: return "LOW";
            case 2: return "MEDIUM";
            case 3: return "HIGH";
            default: return null;
        }
    }

    /**
     * 转换预警类型：String → Integer（用于VO）
     */
    private Integer convertAlertTypeToInt(String alertType) {
        if (alertType == null) return null;
        switch (alertType) {
            case "LOW_STOCK": return 1;
            case "ZERO_STOCK": return 2;
            case "EXPIRING": return 3;
            case "EXPIRED": return 4;
            case "OVERAGED": return 5;
            default: return 1;
        }
    }

    /**
     * 转换预警级别：String → Integer（用于VO）
     */
    private Integer convertAlertLevelToInt(String alertLevel) {
        if (alertLevel == null) return null;
        switch (alertLevel) {
            case "LOW":
            case "INFO": return 1;
            case "MEDIUM":
            case "WARNING": return 2;
            case "HIGH":
            case "CRITICAL": return 3;
            default: return 1;
        }
    }
    
    // ==================== 业务方法 ====================

    @Override
    public void scanAndGenerateAlerts() {
        log.info("开始扫描库存预警...");
        try {
            // 扫描并生成所有类型的预警
            scanAndGenerateAlerts(null);
        } catch (Exception e) {
            log.error("库存预警扫描失败", e);
        }
    }

    @Override
    public IPage<StockAlertVO> pageList(Page<StockAlertVO> page, StockQueryDTO query) {
        try {
            // 转换Integer类型为String类型（匹配数据库字段类型）
            String alertTypeStr = convertIntToAlertType(query.getAlertType());
            
            return baseMapper.queryAlertPage(page, 
                    query.getWarehouseCode(), 
                    query.getProductCode(), 
                    alertTypeStr, 
                    query.getStatus());
        } catch (Exception e) {
            log.error("Query alert page failed", e);
            throw new BusinessException("System error, please try again later");
        }
    }

    @Override
    public Integer getUnhandledCount(Long warehouseId, Long productId) {
        LambdaQueryWrapper<StockAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockAlert::getStatus, 0); // 未处理
        
        if (warehouseId != null) {
            wrapper.eq(StockAlert::getWarehouseCode, String.valueOf(warehouseId));
        }
        if (productId != null) {
            wrapper.eq(StockAlert::getProductCode, String.valueOf(productId));
        }
        
        return Math.toIntExact(this.count(wrapper));
    }

    @Override
    public StockAlertVO getDetail(Long alertId) {
        // 简化实现：直接查询实体并转换
        StockAlert alert = this.getById(alertId);
        if (alert == null) {
            return null;
        }
        
        StockAlertVO vo = new StockAlertVO();
        vo.setId(alert.getId());
        vo.setAlertType(convertAlertTypeToInt(alert.getAlertType()));
        vo.setAlertLevel(convertAlertLevelToInt(alert.getAlertLevel()));
        vo.setWarehouseCode(alert.getWarehouseCode());
        vo.setProductCode(alert.getProductCode());
        vo.setBatchNo(alert.getBatchNo());
        vo.setCurrentQuantity(alert.getCurrentQuantity());
        vo.setThresholdQuantity(alert.getThresholdQuantity());
        vo.setAlertMessage(alert.getAlertMessage());
        vo.setAlertTime(alert.getCreatedTime());
        vo.setStatus(alert.getStatus());
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAlert(Long alertId, String handler, String handleRemark) {
        StockAlert alert = this.getById(alertId);
        if (alert == null) {
            throw new BusinessException("预警记录不存在");
        }
        if (alert.getStatus() == 1) {
            throw new BusinessException("该预警已处理");
        }

        alert.setStatus(1); // 已处理
        alert.setHandledTime(LocalDateTime.now());
        alert.setHandledBy(handler);
        alert.setHandleRemark(handleRemark);
        this.updateById(alert);

        log.info("预警处理完成: alertId={}, handler={}", alertId, handler);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchHandleAlerts(List<Long> alertIds, String handler, String handleRemark) {
        if (alertIds == null || alertIds.isEmpty()) {
            throw new BusinessException("请选择要处理的预警记录");
        }

        int successCount = 0;
        for (Long alertId : alertIds) {
            try {
                handleAlert(alertId, handler, handleRemark);
                successCount++;
            } catch (Exception e) {
                log.error("处理预警失败: alertId={}, error={}", alertId, e.getMessage());
            }
        }

        log.info("批量处理预警完成: 总数={}, 成功={}", alertIds.size(), successCount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ignoreAlert(Long alertId, String handler, String reason) {
        StockAlert alert = this.getById(alertId);
        if (alert == null) {
            throw new BusinessException("预警记录不存在");
        }

        alert.setStatus(4); // 已忽略
        alert.setHandledTime(LocalDateTime.now());
        alert.setHandledBy(handler);
        alert.setHandleRemark("忽略原因：" + reason);
        this.updateById(alert);

        log.info("预警已忽略: alertId={}, handler={}", alertId, handler);
    }

    @Override
    public void sendNotification(Long alertId, String notifyType) {
        StockAlertVO alert = getDetail(alertId);
        if (alert == null) {
            throw new BusinessException("预警记录不存在");
        }

        // TODO: 实现通知发送逻辑
        log.info("发送预警通知: alertId={}, type={}, message={}", 
                alertId, notifyType, alert.getAlertMessage());
        
        // 邮件通知
        if ("EMAIL".equals(notifyType)) {
            sendEmailNotification(alert);
        }
        // 短信通知
        else if ("SMS".equals(notifyType)) {
            sendSmsNotification(alert);
        }
        // 系统通知
        else if ("SYSTEM".equals(notifyType)) {
            sendSystemNotification(alert);
        }
    }

    @Override
    public void batchSendNotifications(List<Long> alertIds, String notifyType) {
        if (alertIds == null || alertIds.isEmpty()) {
            return;
        }

        for (Long alertId : alertIds) {
            try {
                sendNotification(alertId, notifyType);
            } catch (Exception e) {
                log.error("发送预警通知失败: alertId={}, error={}", alertId, e.getMessage());
            }
        }

        log.info("批量发送预警通知完成: count={}, type={}", alertIds.size(), notifyType);
    }

    @Override
    public Map<String, Object> getAlertStatistics(Long warehouseId, String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计各类预警数量
        LambdaQueryWrapper<StockAlert> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(StockAlert::getWarehouseCode, String.valueOf(warehouseId));
        }
        
        // 总预警数
        long totalCount = this.count(wrapper);
        stats.put("totalCount", totalCount);
        
        // 未处理预警数
        wrapper.clear();
        wrapper.eq(StockAlert::getStatus, 0);
        long unhandledCount = this.count(wrapper);
        stats.put("unhandledCount", unhandledCount);
        
        // 已处理预警数
        wrapper.clear();
        wrapper.eq(StockAlert::getStatus, 1);
        long handledCount = this.count(wrapper);
        stats.put("handledCount", handledCount);
        
        // 按类型统计
        Map<String, Long> typeStats = new HashMap<>();
        for (String type : List.of("LOW_STOCK", "ZERO_STOCK", "EXPIRING", "OVERAGED")) {
            wrapper.clear();
            wrapper.eq(StockAlert::getAlertType, type);
            long count = this.count(wrapper);
            typeStats.put(type, count);
        }
        stats.put("typeStats", typeStats);
        
        log.info("预警统计: total={}, unhandled={}, handled={}", totalCount, unhandledCount, handledCount);
        return stats;
    }

    @Transactional(rollbackFor = Exception.class)
    public int scanAndGenerateAlerts(String warehouseCode) {
        int totalCount = 0;

        try {
            // 1. 扫描低库存
            List<StockAlertVO> lowStockAlerts = baseMapper.scanLowStock(warehouseCode);
            totalCount += createAlertsFromVO(lowStockAlerts, "LOW_STOCK");

            // 2. 扫描零库存
            List<StockAlertVO> zeroStockAlerts = baseMapper.scanZeroStock(warehouseCode);
            totalCount += createAlertsFromVO(zeroStockAlerts, "ZERO_STOCK");

            // 3. 扫描即将过期(30天内)
            List<StockAlertVO> expiringAlerts = baseMapper.scanExpiringBatch(30);
            totalCount += createAlertsFromVO(expiringAlerts, "EXPIRING");

            // 4. 扫描库龄超长(90天以上)
            List<StockAlertVO> overagedAlerts = baseMapper.scanOveragedStock(90);
            totalCount += createAlertsFromVO(overagedAlerts, "OVERAGED");

            log.info("库存预警扫描完成: warehouse={}, totalAlerts={}", warehouseCode, totalCount);

        } catch (Exception e) {
            log.error("库存预警扫描失败: warehouse={}, error={}", warehouseCode, e.getMessage(), e);
            throw new BusinessException("库存预警扫描失败: " + e.getMessage());
        }

        return totalCount;
    }

    @Transactional(rollbackFor = Exception.class)
    public void autoHandleExpiredAlerts(Integer days) {
        LocalDateTime expiredTime = LocalDateTime.now().minusDays(days);

        LambdaQueryWrapper<StockAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockAlert::getStatus, 0)  // 未处理
                .lt(StockAlert::getCreatedTime, expiredTime);  // 超过指定天数

        List<StockAlert> expiredAlerts = this.list(wrapper);
        if (expiredAlerts.isEmpty()) {
            return;
        }

        for (StockAlert alert : expiredAlerts) {
            alert.setStatus(2);  // 2=已过期
            alert.setHandledTime(LocalDateTime.now());
            alert.setHandledBy("SYSTEM");
            alert.setHandleRemark("系统自动处理：预警已过期");
        }

        this.updateBatchById(expiredAlerts);

        log.info("自动处理过期预警: count={}, days={}", expiredAlerts.size(), days);
    }

    /**
     * 从VO列表创建预警记录
     */
    private int createAlertsFromVO(List<StockAlertVO> voList, String alertType) {
        if (voList == null || voList.isEmpty()) {
            return 0;
        }

        List<StockAlert> newAlerts = new ArrayList<>();
        for (StockAlertVO vo : voList) {
            // 检查是否已存在相同的未处理预警
            if (isDuplicateAlert(vo.getWarehouseCode(), vo.getProductCode(), vo.getBatchNo(), alertType)) {
                continue;
            }

            StockAlert alert = new StockAlert();
            alert.setWarehouseCode(vo.getWarehouseCode());
            alert.setProductCode(vo.getProductCode());
            alert.setBatchNo(vo.getBatchNo());
            alert.setAlertType(alertType);
            alert.setAlertLevel(convertAlertLevelString(vo.getAlertLevelName()));
            alert.setCurrentQuantity(vo.getCurrentQuantity());
            alert.setThresholdQuantity(vo.getThresholdQuantity());
            alert.setAlertMessage(vo.getAlertMessage());
            alert.setStatus(0);  // 0=未处理
            alert.setCreatedTime(LocalDateTime.now());

            newAlerts.add(alert);
        }

        if (!newAlerts.isEmpty()) {
            this.saveBatch(newAlerts);
            log.info("创建新预警: type={}, count={}", alertType, newAlerts.size());
        }

        return newAlerts.size();
    }

    /**
     * 检查是否存在重复的未处理预警
     */
    private boolean isDuplicateAlert(String warehouseCode, String productCode, String batchNo, String alertType) {
        LambdaQueryWrapper<StockAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockAlert::getWarehouseCode, warehouseCode)
                .eq(StockAlert::getProductCode, productCode)
                .eq(StockAlert::getAlertType, alertType)
                .eq(StockAlert::getStatus, 0);  // 未处理

        if (batchNo != null && !batchNo.isEmpty()) {
            wrapper.eq(StockAlert::getBatchNo, batchNo);
        }

        // 检查最近24小时内是否已有相同预警
        wrapper.ge(StockAlert::getCreatedTime, LocalDateTime.now().minusHours(24));

        return this.count(wrapper) > 0;
    }

    /**
     * 发送邮件通知
     */
    private void sendEmailNotification(StockAlertVO alert) {
        // TODO: 使用Spring Mail发送邮件
        log.info("发送邮件通知: {}", alert.getAlertMessage());
    }

    /**
     * 发送短信通知
     */
    private void sendSmsNotification(StockAlertVO alert) {
        // TODO: 集成阿里云短信服务
        log.info("发送短信通知: {}", alert.getAlertMessage());
    }

    /**
     * 发送系统内通知
     */
    private void sendSystemNotification(StockAlertVO alert) {
        // TODO: 记录到消息中心
        log.info("发送系统通知: {}", alert.getAlertMessage());
    }

    /**
     * 转换预警级别名称为字符串
     */
    private String convertAlertLevelString(String alertLevelName) {
        if (alertLevelName == null) {
            return "INFO";
        }
        switch (alertLevelName) {
            case "提示": return "INFO";
            case "警告": return "WARNING";
            case "严重": return "CRITICAL";
            default: return "INFO";
        }
    }
}
