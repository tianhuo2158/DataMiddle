package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.SafetyStockAdjustmentLog;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.SafetyStockAdjustmentLogMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.SafetyStockAdjustmentService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 安全库存动态调整服务实现
 *
 * @author platform
 * @since 2026-02-11
 */
@Service
public class SafetyStockAdjustmentServiceImpl implements SafetyStockAdjustmentService {

    @Resource
    private SafetyStockAdjustmentLogMapper adjustmentLogMapper;

    @Resource
    private StockMapper stockMapper;

    @Override
    public List<SafetyStockAdjustmentLog> autoAdjustSafetyStock() {
        List<SafetyStockAdjustmentLog> logList = new ArrayList<>();
        
        // 获取所有库存
        List<Stock> stockList = stockMapper.selectList(null);
        
        for (Stock stock : stockList) {
            // 模拟：获取当前安全库存（实际应该从safety_stock表查询）
            int currentSafetyStock = 100;
            
            // 计算日均销量
            BigDecimal dailySalesAvg = calculateDailySalesAvg(stock.getProductId(), stock.getWarehouseId());
            
            // 分析销售趋势
            String salesTrend = analyzeSalesTrend(stock.getProductId(), stock.getWarehouseId());
            
            // 计算销量波动率
            BigDecimal salesVolatility = calculateSalesVolatility(stock.getProductId(), stock.getWarehouseId());
            
            // 计算新的安全库存
            int newSafetyStock = calculateNewSafetyStock(dailySalesAvg, salesTrend, salesVolatility);
            
            // 如果安全库存需要调整（变化超过10%）
            if (Math.abs(newSafetyStock - currentSafetyStock) > currentSafetyStock * 0.1) {
                SafetyStockAdjustmentLog log = new SafetyStockAdjustmentLog();
                log.setProductId(stock.getProductId());
                log.setWarehouseId(stock.getWarehouseId());
                log.setOldSafetyStock(currentSafetyStock);
                log.setNewSafetyStock(newSafetyStock);
                log.setAdjustmentQty(newSafetyStock - currentSafetyStock);
                
                // 计算新的补货点（安全库存 + 补货周期需求）
                int oldReorderPoint = (int) (currentSafetyStock + dailySalesAvg.doubleValue() * 7);
                int newReorderPoint = (int) (newSafetyStock + dailySalesAvg.doubleValue() * 7);
                log.setOldReorderPoint(oldReorderPoint);
                log.setNewReorderPoint(newReorderPoint);
                
                // 设置调整原因
                String reason = generateAdjustmentReason(salesTrend, salesVolatility, currentSafetyStock, newSafetyStock);
                log.setAdjustmentReason(reason);
                
                log.setSalesTrend(salesTrend);
                log.setDailySalesAvg(dailySalesAvg);
                log.setSalesVolatility(salesVolatility);
                log.setAdjustmentType("AUTO");
                log.setAdjustmentRule("Rule: Adjust safety stock based on sales trend and volatility");
                log.setAdjustedBy(1L);  // 系统自动调整
                log.setAdjustmentTime(LocalDateTime.now());
                
                logList.add(log);
                
                // TODO: 实际应该更新safety_stock表中的数据
            }
        }
        
        // 批量保存
        if (!logList.isEmpty()) {
            for (SafetyStockAdjustmentLog log : logList) {
                adjustmentLogMapper.insert(log);
            }
        }
        
        return logList;
    }

    @Override
    public boolean manualAdjustSafetyStock(Long productId, Long warehouseId, Integer newSafetyStock, String adjustmentReason) {
        // 模拟：获取当前安全库存
        int currentSafetyStock = 100;
        
        SafetyStockAdjustmentLog log = new SafetyStockAdjustmentLog();
        log.setProductId(productId);
        log.setWarehouseId(warehouseId);
        log.setOldSafetyStock(currentSafetyStock);
        log.setNewSafetyStock(newSafetyStock);
        log.setAdjustmentQty(newSafetyStock - currentSafetyStock);
        
        // 计算日均销量
        BigDecimal dailySalesAvg = calculateDailySalesAvg(productId, warehouseId);
        
        // 计算新的补货点
        int oldReorderPoint = (int) (currentSafetyStock + dailySalesAvg.doubleValue() * 7);
        int newReorderPoint = (int) (newSafetyStock + dailySalesAvg.doubleValue() * 7);
        log.setOldReorderPoint(oldReorderPoint);
        log.setNewReorderPoint(newReorderPoint);
        
        log.setAdjustmentReason(adjustmentReason);
        log.setDailySalesAvg(dailySalesAvg);
        log.setAdjustmentType("MANUAL");
        log.setAdjustedBy(1L);
        log.setAdjustmentTime(LocalDateTime.now());
        
        // 保存调整记录
        adjustmentLogMapper.insert(log);
        
        // TODO: 更新safety_stock表中的数据
        
        return true;
    }

    @Override
    public List<SafetyStockAdjustmentLog> getLogByProduct(Long productId) {
        return adjustmentLogMapper.selectList(
            new LambdaQueryWrapper<SafetyStockAdjustmentLog>()
                .eq(SafetyStockAdjustmentLog::getProductId, productId)
                .orderByDesc(SafetyStockAdjustmentLog::getAdjustmentTime)
        );
    }

    @Override
    public Page<SafetyStockAdjustmentLog> getPage(Integer page, Integer size, Map<String, Object> params) {
        Page<SafetyStockAdjustmentLog> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SafetyStockAdjustmentLog> wrapper = new LambdaQueryWrapper<>();
        
        if (params.containsKey("productId")) {
            wrapper.eq(SafetyStockAdjustmentLog::getProductId, params.get("productId"));
        }
        if (params.containsKey("adjustmentType")) {
            wrapper.eq(SafetyStockAdjustmentLog::getAdjustmentType, params.get("adjustmentType"));
        }
        
        wrapper.orderByDesc(SafetyStockAdjustmentLog::getAdjustmentTime);
        return adjustmentLogMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public SafetyStockAdjustmentLog getById(Long id) {
        return adjustmentLogMapper.selectById(id);
    }

    /**
     * 计算日均销量（模拟）
     */
    private BigDecimal calculateDailySalesAvg(Long productId, Long warehouseId) {
        // 模拟：实际应该查询近30天的销售记录
        double random = 5 + Math.random() * 15;  // 5-20之间的随机数
        return BigDecimal.valueOf(random).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 分析销售趋势
     */
    private String analyzeSalesTrend(Long productId, Long warehouseId) {
        // 模拟：实际应该比较近期销量与历史销量
        double random = Math.random();
        if (random < 0.3) {
            return "RISING";
        } else if (random < 0.6) {
            return "STABLE";
        } else {
            return "FALLING";
        }
    }

    /**
     * 计算销量波动率
     */
    private BigDecimal calculateSalesVolatility(Long productId, Long warehouseId) {
        // 模拟：实际应该计算销量的标准差/平均值
        double random = 0.1 + Math.random() * 0.3;  // 0.1-0.4之间
        return BigDecimal.valueOf(random).setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * 计算新的安全库存
     */
    private int calculateNewSafetyStock(BigDecimal dailySalesAvg, String salesTrend, BigDecimal salesVolatility) {
        // 基础安全库存 = 日均销量 × 补货周期（7天）
        double baseSafetyStock = dailySalesAvg.doubleValue() * 7;
        
        // 根据销售趋势调整系数
        double trendFactor = 1.0;
        if ("RISING".equals(salesTrend)) {
            trendFactor = 1.3;  // 上升趋势：增加30%
        } else if ("FALLING".equals(salesTrend)) {
            trendFactor = 0.8;  // 下降趋势：减少20%
        }
        
        // 根据波动率调整系数
        double volatilityFactor = 1.0 + salesVolatility.doubleValue();
        
        // 新安全库存 = 基础安全库存 × 趋势系数 × 波动系数
        double newSafetyStock = baseSafetyStock * trendFactor * volatilityFactor;
        
        return (int) Math.round(newSafetyStock);
    }

    /**
     * 生成调整原因
     */
    private String generateAdjustmentReason(String salesTrend, BigDecimal salesVolatility, 
                                           int oldSafetyStock, int newSafetyStock) {
        StringBuilder reason = new StringBuilder();
        
        if ("RISING".equals(salesTrend)) {
            reason.append("Sales trend is rising, ");
        } else if ("FALLING".equals(salesTrend)) {
            reason.append("Sales trend is falling, ");
        } else {
            reason.append("Sales trend is stable, ");
        }
        
        if (salesVolatility.compareTo(new BigDecimal("0.25")) > 0) {
            reason.append("high volatility (").append(salesVolatility).append("), ");
        } else if (salesVolatility.compareTo(new BigDecimal("0.15")) > 0) {
            reason.append("medium volatility (").append(salesVolatility).append("), ");
        } else {
            reason.append("low volatility (").append(salesVolatility).append("), ");
        }
        
        if (newSafetyStock > oldSafetyStock) {
            reason.append("increase safety stock to reduce stockout risk");
        } else {
            reason.append("decrease safety stock to improve capital efficiency");
        }
        
        return reason.toString();
    }
}
