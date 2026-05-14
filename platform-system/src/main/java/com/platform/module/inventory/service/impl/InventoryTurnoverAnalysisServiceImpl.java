package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.InventoryTurnoverAnalysis;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.InventoryTurnoverAnalysisMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.InventoryTurnoverAnalysisService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 库存周转率分析服务实现
 *
 * @author platform
 * @since 2026-02-11
 */
@Service
public class InventoryTurnoverAnalysisServiceImpl implements InventoryTurnoverAnalysisService {

    @Resource
    private InventoryTurnoverAnalysisMapper turnoverAnalysisMapper;

    @Resource
    private StockMapper stockMapper;

    @Override
    public List<InventoryTurnoverAnalysis> calculateTurnoverRate(String period) {
        List<InventoryTurnoverAnalysis> analysisList = new ArrayList<>();
        
        // 计算周期天数
        int periodDays = getPeriodDays(period);
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(periodDays);
        
        // 获取所有库存
        List<Stock> stockList = stockMapper.selectList(null);
        
        for (Stock stock : stockList) {
            InventoryTurnoverAnalysis analysis = new InventoryTurnoverAnalysis();
            analysis.setProductId(stock.getProductId());
            analysis.setWarehouseId(stock.getWarehouseId());
            analysis.setAnalysisPeriod(period);
            analysis.setPeriodStartDate(startDate);
            analysis.setPeriodEndDate(endDate);
            
            // 模拟：计算平均库存（实际应该查询历史库存记录）
            BigDecimal avgStock = BigDecimal.valueOf(stock.getAvailableQuantity());
            analysis.setAvgStock(avgStock);
            
            // 模拟：平均库存价值
            BigDecimal avgStockValue = avgStock.multiply(BigDecimal.valueOf(100));
            analysis.setAvgStockValue(avgStockValue);
            
            // 模拟：总销量（实际应该查询销售记录）
            int totalSalesQty = (int) (Math.random() * 500);
            analysis.setTotalSalesQty(totalSalesQty);
            
            // 模拟：总销售额
            BigDecimal totalSalesValue = BigDecimal.valueOf(totalSalesQty).multiply(BigDecimal.valueOf(120));
            analysis.setTotalSalesValue(totalSalesValue);
            
            // 计算周转率（销售数量 / 平均库存）
            BigDecimal turnoverRate = BigDecimal.ZERO;
            if (avgStock.compareTo(BigDecimal.ZERO) > 0) {
                turnoverRate = BigDecimal.valueOf(totalSalesQty)
                    .divide(avgStock, 4, RoundingMode.HALF_UP);
            }
            analysis.setTurnoverRate(turnoverRate);
            
            // 计算周转天数（周期天数 / 周转率）
            BigDecimal turnoverDays = BigDecimal.ZERO;
            if (turnoverRate.compareTo(BigDecimal.ZERO) > 0) {
                turnoverDays = BigDecimal.valueOf(periodDays)
                    .divide(turnoverRate, 2, RoundingMode.HALF_UP);
            }
            analysis.setTurnoverDays(turnoverDays);
            
            // 评级
            String rating = determineTurnoverRating(turnoverRate, periodDays);
            analysis.setTurnoverRating(rating);
            analysis.setRatingReason(generateRatingReason(rating, turnoverRate, turnoverDays));
            
            // 优化建议
            analysis.setOptimizationSuggestion(generateOptimizationSuggestion(rating));
            
            analysisList.add(analysis);
        }
        
        // 批量保存
        if (!analysisList.isEmpty()) {
            for (InventoryTurnoverAnalysis analysis : analysisList) {
                turnoverAnalysisMapper.insert(analysis);
            }
        }
        
        // 计算整体周转率
        if (!analysisList.isEmpty()) {
            InventoryTurnoverAnalysis overall = calculateOverallTurnover(analysisList, period, startDate, endDate);
            if (overall != null) {
                turnoverAnalysisMapper.insert(overall);
                analysisList.add(overall);
            }
        }
        
        return analysisList;
    }

    @Override
    public InventoryTurnoverAnalysis getByProduct(Long productId) {
        return turnoverAnalysisMapper.selectOne(
            new LambdaQueryWrapper<InventoryTurnoverAnalysis>()
                .eq(InventoryTurnoverAnalysis::getProductId, productId)
                .orderByDesc(InventoryTurnoverAnalysis::getPeriodEndDate)
                .last("LIMIT 1")
        );
    }

    @Override
    public List<InventoryTurnoverAnalysis> getByRating(String rating) {
        return turnoverAnalysisMapper.selectList(
            new LambdaQueryWrapper<InventoryTurnoverAnalysis>()
                .eq(InventoryTurnoverAnalysis::getTurnoverRating, rating)
                .orderByAsc(InventoryTurnoverAnalysis::getTurnoverRate)
        );
    }

    @Override
    public Page<InventoryTurnoverAnalysis> getPage(Integer page, Integer size, Map<String, Object> params) {
        Page<InventoryTurnoverAnalysis> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<InventoryTurnoverAnalysis> wrapper = new LambdaQueryWrapper<>();
        
        if (params.containsKey("rating")) {
            wrapper.eq(InventoryTurnoverAnalysis::getTurnoverRating, params.get("rating"));
        }
        if (params.containsKey("period")) {
            wrapper.eq(InventoryTurnoverAnalysis::getAnalysisPeriod, params.get("period"));
        }
        
        wrapper.orderByDesc(InventoryTurnoverAnalysis::getTurnoverRate);
        return turnoverAnalysisMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public InventoryTurnoverAnalysis getById(Long id) {
        return turnoverAnalysisMapper.selectById(id);
    }

    /**
     * 获取周期天数
     */
    private int getPeriodDays(String period) {
        switch (period) {
            case "DAILY":
                return 1;
            case "WEEKLY":
                return 7;
            case "MONTHLY":
                return 30;
            case "QUARTERLY":
                return 90;
            case "YEARLY":
                return 365;
            default:
                return 30;
        }
    }

    /**
     * 确定周转率评级
     */
    private String determineTurnoverRating(BigDecimal turnoverRate, int periodDays) {
        // 将周转率标准化为月度标准（假设一个月为基准）
        BigDecimal monthlyRate = turnoverRate.multiply(BigDecimal.valueOf(30.0 / periodDays));
        
        if (monthlyRate.compareTo(new BigDecimal("3")) >= 0) {
            return "EXCELLENT";
        } else if (monthlyRate.compareTo(new BigDecimal("1.5")) >= 0) {
            return "GOOD";
        } else if (monthlyRate.compareTo(new BigDecimal("0.5")) >= 0) {
            return "AVERAGE";
        } else {
            return "POOR";
        }
    }

    /**
     * 生成评级原因
     */
    private String generateRatingReason(String rating, BigDecimal turnoverRate, BigDecimal turnoverDays) {
        switch (rating) {
            case "EXCELLENT":
                return "High turnover rate (" + turnoverRate + " times), efficient inventory management";
            case "GOOD":
                return "Good turnover rate (" + turnoverRate + " times), room for improvement";
            case "AVERAGE":
                return "Average turnover rate (" + turnoverRate + " times), need optimization";
            case "POOR":
                return "Low turnover rate (" + turnoverRate + " times), urgent optimization needed";
            default:
                return "No sufficient data for rating";
        }
    }

    /**
     * 生成优化建议
     */
    private String generateOptimizationSuggestion(String rating) {
        switch (rating) {
            case "EXCELLENT":
                return "Maintain current strategy, monitor for potential stockout risks";
            case "GOOD":
                return "Consider slight stock reduction to improve capital efficiency";
            case "AVERAGE":
                return "Reduce safety stock levels, increase marketing efforts";
            case "POOR":
                return "Urgent: Review demand forecast, consider clearance or return to supplier";
            default:
                return "Collect more data for analysis";
        }
    }

    /**
     * 计算整体周转率
     */
    private InventoryTurnoverAnalysis calculateOverallTurnover(
        List<InventoryTurnoverAnalysis> analysisList,
        String period,
        LocalDate startDate,
        LocalDate endDate
    ) {
        BigDecimal totalAvgStock = BigDecimal.ZERO;
        BigDecimal totalAvgStockValue = BigDecimal.ZERO;
        int totalSalesQty = 0;
        BigDecimal totalSalesValue = BigDecimal.ZERO;
        
        for (InventoryTurnoverAnalysis analysis : analysisList) {
            if (analysis.getProductId() != null) {  // 排除已经计算的整体数据
                totalAvgStock = totalAvgStock.add(analysis.getAvgStock());
                totalAvgStockValue = totalAvgStockValue.add(analysis.getAvgStockValue());
                totalSalesQty += analysis.getTotalSalesQty();
                totalSalesValue = totalSalesValue.add(analysis.getTotalSalesValue());
            }
        }
        
        if (totalAvgStock.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        
        InventoryTurnoverAnalysis overall = new InventoryTurnoverAnalysis();
        overall.setProductId(null);  // NULL表示整体
        overall.setProductName("Overall Warehouse");
        overall.setWarehouseId(null);
        overall.setAnalysisPeriod(period);
        overall.setPeriodStartDate(startDate);
        overall.setPeriodEndDate(endDate);
        overall.setAvgStock(totalAvgStock);
        overall.setAvgStockValue(totalAvgStockValue);
        overall.setTotalSalesQty(totalSalesQty);
        overall.setTotalSalesValue(totalSalesValue);
        
        // 计算整体周转率
        BigDecimal turnoverRate = BigDecimal.valueOf(totalSalesQty)
            .divide(totalAvgStock, 4, RoundingMode.HALF_UP);
        overall.setTurnoverRate(turnoverRate);
        
        // 计算周转天数
        int periodDays = getPeriodDays(period);
        BigDecimal turnoverDays = BigDecimal.valueOf(periodDays)
            .divide(turnoverRate, 2, RoundingMode.HALF_UP);
        overall.setTurnoverDays(turnoverDays);
        
        // 评级
        String rating = determineTurnoverRating(turnoverRate, periodDays);
        overall.setTurnoverRating(rating);
        overall.setRatingReason(generateRatingReason(rating, turnoverRate, turnoverDays));
        overall.setOptimizationSuggestion("Overall warehouse performance is " + rating.toLowerCase() + 
            ", focus on slow-moving items");
        
        return overall;
    }

    @Override
    public void deleteById(Long id) {
        turnoverAnalysisMapper.deleteById(id);
    }
}
