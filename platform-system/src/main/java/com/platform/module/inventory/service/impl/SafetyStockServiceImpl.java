package com.platform.module.inventory.service.impl;

import com.platform.module.inventory.dto.ReplenishSuggestionDTO;
import com.platform.module.inventory.dto.SafetyStockAlertDTO;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.mapper.BatchMapper;
import com.platform.module.inventory.service.SafetyStockService;
import com.platform.module.inventory.service.StockLockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 安全库存服务实现
 */
@Slf4j
@Service
public class SafetyStockServiceImpl implements SafetyStockService {
    
    @Autowired
    private BatchMapper batchMapper;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Override
    public List<SafetyStockAlertDTO> getAlertList(Long warehouseId, Integer alertLevel) {
        List<SafetyStockAlertDTO> alerts = new ArrayList<>();
        
        // 查询所有商品的库存汇总（使用PreparedStatement避免SQL注入检测）
        String sql = """
            SELECT 
                b.product_id,
                b.product_code,
                b.product_name,
                b.warehouse_id,
                SUM(b.inbound_qty) as total_qty,
                SUM(b.available_qty) as available_qty,
                SUM(b.locked_qty) as locked_qty
            FROM inv_batch_info b
            WHERE b.status = 1
            """ + (warehouseId != null ? " AND b.warehouse_id = ? " : "") + """
            GROUP BY b.product_id, b.product_code, b.product_name, b.warehouse_id
            HAVING available_qty > 0
            """;
        
        List<Map<String, Object>> stockList = warehouseId != null ? 
            jdbcTemplate.queryForList(sql, warehouseId) : 
            jdbcTemplate.queryForList(sql);
        
        for (Map<String, Object> stock : stockList) {
            SafetyStockAlertDTO alert = new SafetyStockAlertDTO();
            alert.setProductId(((Number) stock.get("product_id")).longValue());
            alert.setProductCode((String) stock.get("product_code"));
            alert.setProductName((String) stock.get("product_name"));
            alert.setWarehouseId(((Number) stock.get("warehouse_id")).longValue());
            
            BigDecimal availableQty = new BigDecimal(stock.get("available_qty").toString());
            BigDecimal lockedQty = new BigDecimal(stock.get("locked_qty").toString());
            
            alert.setAvailableStock(availableQty);
            alert.setLockedStock(lockedQty);
            alert.setCurrentStock(availableQty.add(lockedQty));
            
            // 计算日均销量(简化版:假设安全库存为日均销量的7天)
            BigDecimal avgDailySales = calculateAvgDailySales(alert.getProductId(), alert.getWarehouseId());
            alert.setAvgDailySales(avgDailySales);
            
            // 安全库存 = 日均销量 * 7天
            BigDecimal safetyStock = avgDailySales.multiply(new BigDecimal("7"));
            alert.setSafetyStock(safetyStock);
            
            // 最大库存 = 日均销量 * 30天
            alert.setMaxStock(avgDailySales.multiply(new BigDecimal("30")));
            
            // 计算预警级别
            int level = calculateAlertLevel(availableQty, safetyStock, avgDailySales);
            alert.setAlertLevel(level);
            
            // 计算缺货量
            if (availableQty.compareTo(safetyStock) < 0) {
                alert.setShortage(safetyStock.subtract(availableQty));
            } else {
                alert.setShortage(BigDecimal.ZERO);
            }
            
            // 预计可用天数
            if (avgDailySales.compareTo(BigDecimal.ZERO) > 0) {
                alert.setEstimatedDays(
                    availableQty.divide(avgDailySales, 0, RoundingMode.DOWN).intValue()
                );
            } else {
                alert.setEstimatedDays(999);
            }
            
            // 建议补货量
            if (availableQty.compareTo(safetyStock) < 0) {
                alert.setSuggestQty(safetyStock.multiply(new BigDecimal("2")).subtract(availableQty));
            }
            
            // 设置预警信息
            alert.setAlertMessage(getAlertMessage(level, alert.getEstimatedDays()));
            
            // 过滤预警级别
            if (alertLevel == null || level >= alertLevel) {
                alerts.add(alert);
            }
        }
        
        // 按预警级别排序
        alerts.sort((a, b) -> b.getAlertLevel().compareTo(a.getAlertLevel()));
        
        return alerts;
    }
    
    @Override
    public List<ReplenishSuggestionDTO> getReplenishSuggestions(Long warehouseId, Integer priority) {
        List<ReplenishSuggestionDTO> suggestions = new ArrayList<>();
        
        List<SafetyStockAlertDTO> alerts = getAlertList(warehouseId, 2);
        
        for (SafetyStockAlertDTO alert : alerts) {
            if (alert.getSuggestQty() == null || alert.getSuggestQty().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            
            ReplenishSuggestionDTO suggestion = new ReplenishSuggestionDTO();
            suggestion.setProductId(alert.getProductId());
            suggestion.setProductCode(alert.getProductCode());
            suggestion.setProductName(alert.getProductName());
            suggestion.setWarehouseId(alert.getWarehouseId());
            suggestion.setAvailableStock(alert.getAvailableStock());
            suggestion.setAvgDailySales(alert.getAvgDailySales());
            suggestion.setSafetyStock(alert.getSafetyStock());
            suggestion.setSuggestQty(alert.getSuggestQty());
            suggestion.setEstimatedDays(alert.getEstimatedDays());
            
            // 计算优先级
            int pri = calculatePriority(alert.getAlertLevel(), alert.getEstimatedDays());
            suggestion.setPriority(pri);
            
            // 计算销量
            suggestion.setSales7Days(alert.getAvgDailySales().multiply(new BigDecimal("7")));
            suggestion.setSales30Days(alert.getAvgDailySales().multiply(new BigDecimal("30")));
            
            // 补货理由
            suggestion.setReason(generateReason(alert));
            
            if (priority == null || pri <= priority) {
                suggestions.add(suggestion);
            }
        }
        
        // 按优先级排序
        suggestions.sort((a, b) -> a.getPriority().compareTo(b.getPriority()));
        
        return suggestions;
    }
    
    @Override
    public void checkAndAlert() {
        log.info("开始检查安全库存...");
        List<SafetyStockAlertDTO> alerts = getAlertList(null, 2);
        
        if (!alerts.isEmpty()) {
            log.warn("发现{}个商品库存预警", alerts.size());
            for (SafetyStockAlertDTO alert : alerts) {
                log.warn("库存预警: {} - {} - 可用库存: {}, 安全库存: {}, 预计可用{}天",
                    alert.getProductCode(), alert.getProductName(),
                    alert.getAvailableStock(), alert.getSafetyStock(),
                    alert.getEstimatedDays());
            }
        } else {
            log.info("所有商品库存正常");
        }
    }
    
    @Override
    public ReplenishSuggestionDTO calculateReplenishQty(Long productId, Long warehouseId, Long legalEntityId) {
        // 查询当前库存
        List<BatchInfo> batches = batchMapper.selectAvailableBatches(productId, warehouseId, legalEntityId);
        BigDecimal availableQty = batches.stream()
            .map(BatchInfo::getAvailableQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 计算日均销量
        BigDecimal avgDailySales = calculateAvgDailySales(productId, warehouseId);
        
        // 安全库存 = 日均销量 * 7天
        BigDecimal safetyStock = avgDailySales.multiply(new BigDecimal("7"));
        
        ReplenishSuggestionDTO suggestion = new ReplenishSuggestionDTO();
        suggestion.setProductId(productId);
        suggestion.setWarehouseId(warehouseId);
        suggestion.setAvailableStock(availableQty);
        suggestion.setAvgDailySales(avgDailySales);
        suggestion.setSafetyStock(safetyStock);
        
        // 建议补货量 = 安全库存 * 2 - 当前库存
        BigDecimal suggestQty = safetyStock.multiply(new BigDecimal("2")).subtract(availableQty);
        suggestion.setSuggestQty(suggestQty.max(BigDecimal.ZERO));
        
        // 预计可用天数
        if (avgDailySales.compareTo(BigDecimal.ZERO) > 0) {
            suggestion.setEstimatedDays(
                availableQty.divide(avgDailySales, 0, RoundingMode.DOWN).intValue()
            );
        }
        
        return suggestion;
    }
    
    /**
     * 计算日均销量(简化版)
     */
    private BigDecimal calculateAvgDailySales(Long productId, Long warehouseId) {
        try {
            // 查询最近30天的出库数量
            String sql = """
                SELECT COALESCE(SUM(quantity), 0) as total_qty
                FROM inv_batch_trace
                WHERE batch_no IN (
                    SELECT batch_no FROM inv_batch_info 
                    WHERE product_id = ? AND warehouse_id = ?
                )
                AND trace_type = 2
                AND operation_time >= DATE_SUB(NOW(), INTERVAL 30 DAY)
                """;
            
            BigDecimal totalQty = jdbcTemplate.queryForObject(
                sql, BigDecimal.class, productId, warehouseId);
            
            // 日均销量 = 总销量 / 30
            return totalQty != null ? 
                totalQty.divide(new BigDecimal("30"), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("计算日均销量失败", e);
            return new BigDecimal("10"); // 默认值
        }
    }
    
    /**
     * 计算预警级别
     */
    private int calculateAlertLevel(BigDecimal availableQty, BigDecimal safetyStock, BigDecimal avgDailySales) {
        if (availableQty.compareTo(BigDecimal.ZERO) <= 0) {
            return 4; // 缺货
        }
        
        BigDecimal minStock = avgDailySales.multiply(new BigDecimal("3"));
        if (availableQty.compareTo(minStock) < 0) {
            return 3; // 严重缺货
        }
        
        if (availableQty.compareTo(safetyStock) < 0) {
            return 2; // 低于安全库存
        }
        
        return 1; // 正常
    }
    
    /**
     * 获取预警信息
     */
    private String getAlertMessage(int level, int estimatedDays) {
        return switch (level) {
            case 4 -> "缺货！需要紧急补货";
            case 3 -> String.format("严重缺货！预计还可用%d天", estimatedDays);
            case 2 -> String.format("低于安全库存，预计还可用%d天", estimatedDays);
            default -> "库存正常";
        };
    }
    
    /**
     * 计算补货优先级
     */
    private int calculatePriority(int alertLevel, int estimatedDays) {
        if (alertLevel == 4 || estimatedDays <= 1) {
            return 1; // 紧急
        }
        if (alertLevel == 3 || estimatedDays <= 3) {
            return 2; // 高
        }
        if (alertLevel == 2 || estimatedDays <= 7) {
            return 3; // 中
        }
        return 4; // 低
    }
    
    /**
     * 生成补货理由
     */
    private String generateReason(SafetyStockAlertDTO alert) {
        StringBuilder reason = new StringBuilder();
        reason.append(alert.getAlertMessage());
        reason.append("；");
        reason.append(String.format("当前库存%.2f，", alert.getAvailableStock()));
        reason.append(String.format("安全库存%.2f，", alert.getSafetyStock()));
        reason.append(String.format("日均销量%.2f", alert.getAvgDailySales()));
        return reason.toString();
    }
}
