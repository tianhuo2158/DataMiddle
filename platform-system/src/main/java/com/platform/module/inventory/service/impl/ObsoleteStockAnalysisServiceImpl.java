package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.ObsoleteStockAnalysis;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.ObsoleteStockAnalysisMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.ObsoleteStockAnalysisService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 呆滞库存分析服务实现
 *
 * @author platform
 * @since 2026-02-11
 */
@Service
public class ObsoleteStockAnalysisServiceImpl implements ObsoleteStockAnalysisService {

    @Resource
    private ObsoleteStockAnalysisMapper obsoleteStockAnalysisMapper;

    @Resource
    private StockMapper stockMapper;

    @Override
    public List<ObsoleteStockAnalysis> analyzeObsoleteStock() {
        List<ObsoleteStockAnalysis> analysisList = new ArrayList<>();
        
        // 获取所有库存
        List<Stock> stockList = stockMapper.selectList(null);
        
        for (Stock stock : stockList) {
            // 模拟：计算无销售天数（实际应该查询销售记录）
            int daysNoSales = calculateDaysNoSales(stock.getProductId(), stock.getWarehouseId());
            
            // 只分析超过30天无销售的商品
            if (daysNoSales >= 30) {
                ObsoleteStockAnalysis analysis = new ObsoleteStockAnalysis();
                analysis.setProductId(stock.getProductId());
                analysis.setWarehouseId(stock.getWarehouseId());
                analysis.setCurrentStock(stock.getAvailableQuantity());
                
                // 模拟库存价值计算（实际应该根据成本价计算）
                BigDecimal stockValue = BigDecimal.valueOf(stock.getAvailableQuantity()).multiply(BigDecimal.valueOf(100));
                analysis.setStockValue(stockValue);
                
                // 设置最后销售日期
                LocalDateTime lastSaleDate = LocalDateTime.now().minusDays(daysNoSales);
                analysis.setLastSaleDate(lastSaleDate);
                analysis.setDaysNoSales(daysNoSales);
                
                // 模拟近期销量（实际应该查询销售记录）
                analysis.setLast30DaysSales(0);
                analysis.setLast60DaysSales(daysNoSales <= 60 ? 5 : 0);
                analysis.setLast90DaysSales(daysNoSales <= 90 ? 10 : 0);
                
                // 确定呆滞等级
                String level = determineObsoleteLevel(daysNoSales);
                analysis.setObsoleteLevel(level);
                
                // 生成呆滞原因
                analysis.setObsoleteReason(generateObsoleteReason(daysNoSales, level));
                
                // 生成处置建议
                analysis.setDisposalSuggestion(generateDisposalSuggestion(level, stockValue));
                
                // 估算损失
                BigDecimal estimatedLoss = stockValue.multiply(getDiscountRate(level));
                analysis.setEstimatedLoss(estimatedLoss);
                
                analysis.setStatus("PENDING");
                analysis.setAnalysisDate(LocalDate.now());
                
                analysisList.add(analysis);
            }
        }
        
        // 批量保存
        if (!analysisList.isEmpty()) {
            for (ObsoleteStockAnalysis analysis : analysisList) {
                obsoleteStockAnalysisMapper.insert(analysis);
            }
        }
        
        return analysisList;
    }

    @Override
    public List<ObsoleteStockAnalysis> getByLevel(String level) {
        return obsoleteStockAnalysisMapper.selectList(
            new LambdaQueryWrapper<ObsoleteStockAnalysis>()
                .eq(ObsoleteStockAnalysis::getObsoleteLevel, level)
                .orderByDesc(ObsoleteStockAnalysis::getDaysNoSales)
        );
    }

    @Override
    public List<ObsoleteStockAnalysis> getByDays(Integer minDays) {
        return obsoleteStockAnalysisMapper.selectList(
            new LambdaQueryWrapper<ObsoleteStockAnalysis>()
                .ge(ObsoleteStockAnalysis::getDaysNoSales, minDays)
                .orderByDesc(ObsoleteStockAnalysis::getDaysNoSales)
        );
    }

    @Override
    public Page<ObsoleteStockAnalysis> getPage(Integer page, Integer size, Map<String, Object> params) {
        Page<ObsoleteStockAnalysis> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ObsoleteStockAnalysis> wrapper = new LambdaQueryWrapper<>();
        
        if (params.containsKey("level")) {
            wrapper.eq(ObsoleteStockAnalysis::getObsoleteLevel, params.get("level"));
        }
        if (params.containsKey("minDays")) {
            wrapper.ge(ObsoleteStockAnalysis::getDaysNoSales, params.get("minDays"));
        }
        
        wrapper.orderByDesc(ObsoleteStockAnalysis::getDaysNoSales);
        return obsoleteStockAnalysisMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public ObsoleteStockAnalysis getById(Long id) {
        return obsoleteStockAnalysisMapper.selectById(id);
    }

    @Override
    public boolean updateDisposalSuggestion(Long id, String disposalSuggestion) {
        ObsoleteStockAnalysis analysis = new ObsoleteStockAnalysis();
        analysis.setId(id);
        analysis.setDisposalSuggestion(disposalSuggestion);
        return obsoleteStockAnalysisMapper.updateById(analysis) > 0;
    }

    /**
     * 计算无销售天数（模拟）
     */
    private int calculateDaysNoSales(Long productId, Long warehouseId) {
        // 模拟：实际应该查询最后一次销售记录
        return (int) (Math.random() * 120);
    }

    /**
     * 确定呆滞等级
     */
    private String determineObsoleteLevel(int daysNoSales) {
        if (daysNoSales >= 90) {
            return "SEVERE";
        } else if (daysNoSales >= 60) {
            return "HIGH";
        } else if (daysNoSales >= 45) {
            return "MEDIUM";
        } else if (daysNoSales >= 30) {
            return "LOW";
        } else {
            return "NORMAL";
        }
    }

    /**
     * 生成呆滞原因
     */
    private String generateObsoleteReason(int daysNoSales, String level) {
        if ("SEVERE".equals(level)) {
            return "No sales in " + daysNoSales + " days, may be seasonal product or discontinued";
        } else if ("HIGH".equals(level)) {
            return "Low sales velocity, market demand decreased significantly";
        } else {
            return "Sales slower than expected, need attention";
        }
    }

    /**
     * 生成处置建议
     */
    private String generateDisposalSuggestion(String level, BigDecimal stockValue) {
        if ("SEVERE".equals(level)) {
            return "Promotion discount 50% or return to supplier";
        } else if ("HIGH".equals(level)) {
            return "Bundle sale or clearance discount 30%";
        } else {
            return "Increase marketing efforts or minor discount 10-20%";
        }
    }

    /**
     * 获取折扣率（用于损失估算）
     */
    private BigDecimal getDiscountRate(String level) {
        switch (level) {
            case "SEVERE":
                return new BigDecimal("0.50");
            case "HIGH":
                return new BigDecimal("0.30");
            case "MEDIUM":
                return new BigDecimal("0.20");
            default:
                return new BigDecimal("0.10");
        }
    }
}
