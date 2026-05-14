package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.entity.StockTurnoverAnalysis;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.mapper.StockTurnoverAnalysisMapper;
import com.platform.module.inventory.service.StockTurnoverAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 库存周转分析服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockTurnoverAnalysisServiceImpl implements StockTurnoverAnalysisService {
    
    private final StockTurnoverAnalysisMapper analysisMapper;
    private final StockMapper stockMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer executeAnalysis(Map<String, Object> params) {
        Long legalEntityId = Long.parseLong(params.getOrDefault("legalEntityId", "1").toString());
        Long warehouseId = params.get("warehouseId") != null ? 
                          Long.parseLong(params.get("warehouseId").toString()) : null;
        
        // 解析分析周期
        LocalDate startDate = LocalDate.parse(params.getOrDefault("startDate", "2026-01-01").toString());
        LocalDate endDate = LocalDate.parse(params.getOrDefault("endDate", LocalDate.now().toString()).toString());
        
        log.info("开始执行周转分析 - 法人主体ID: {}, 仓库ID: {}, 周期: {} ~ {}", 
                legalEntityId, warehouseId, startDate, endDate);
        
        // 查询库存记录
        LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Stock::getLegalEntityId, legalEntityId);
        if (warehouseId != null) {
            wrapper.eq(Stock::getWarehouseId, warehouseId);
        }
        
        List<Stock> stockList = stockMapper.selectList(wrapper);
        log.info("查询到库存记录数: {}", stockList.size());
        
        int analyzedCount = 0;
        LocalDate today = LocalDate.now();
        String analysisNoPrefix = "TA" + today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询当天已生成的最大序号
        LambdaQueryWrapper<StockTurnoverAnalysis> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.likeRight(StockTurnoverAnalysis::getAnalysisNo, analysisNoPrefix);
        countWrapper.orderByDesc(StockTurnoverAnalysis::getAnalysisNo);
        countWrapper.last("LIMIT 1");
        StockTurnoverAnalysis lastAnalysis = analysisMapper.selectOne(countWrapper);
        
        int sequence = 1;
        if (lastAnalysis != null && lastAnalysis.getAnalysisNo() != null) {
            String lastNo = lastAnalysis.getAnalysisNo();
            if (lastNo.length() > analysisNoPrefix.length()) {
                try {
                    sequence = Integer.parseInt(lastNo.substring(analysisNoPrefix.length())) + 1;
                } catch (NumberFormatException e) {
                    log.warn("解析序号失败: {}", lastNo);
                }
            }
        }
        
        for (Stock stock : stockList) {
            // 核心算法：计算周转率和呆滞情况
            StockTurnoverAnalysis analysis = calculateTurnoverAnalysis(stock, legalEntityId, 
                                                                        today, startDate, endDate);
            
            if (analysis != null) {
                // 生成分析单号
                String analysisNo = analysisNoPrefix + String.format("%03d", sequence++);
                analysis.setAnalysisNo(analysisNo);
                analysis.setCreatedTime(LocalDateTime.now());
                
                analysisMapper.insert(analysis);
                analyzedCount++;
                
                log.info("生成周转分析 - 单号: {}, 商品ID: {}, 周转率: {}, 呆滞程度: {}", 
                        analysisNo, stock.getProductId(), analysis.getTurnoverRate(), 
                        analysis.getStagnantLevel());
            }
        }
        
        log.info("周转分析完成 - 共分析 {} 条记录", analyzedCount);
        return analyzedCount;
    }
    
    /**
     * 核心算法：计算周转率和呆滞分析
     */
    private StockTurnoverAnalysis calculateTurnoverAnalysis(Stock stock, Long legalEntityId,
                                                           LocalDate analysisDate,
                                                           LocalDate periodStart,
                                                           LocalDate periodEnd) {
        // 模拟数据（实际应从销售记录表查询）
        BigDecimal beginningStock = BigDecimal.valueOf(500);  // 期初库存
        BigDecimal endingStock = stock.getAvailableQuantity() != null ? 
                                 BigDecimal.valueOf(stock.getAvailableQuantity()) : BigDecimal.ZERO;  // 期末库存
        
        // 计算平均库存
        BigDecimal avgStock = beginningStock.add(endingStock)
                                           .divide(BigDecimal.valueOf(2), 3, RoundingMode.HALF_UP);
        
        // 模拟销售数据（实际应从销售记录表查询）
        BigDecimal totalSalesQuantity = BigDecimal.valueOf(100);  // 总销售量
        BigDecimal unitCost = BigDecimal.valueOf(50);  // 默认单价50元
        BigDecimal totalSalesCost = totalSalesQuantity.multiply(unitCost);  // 总销售成本
        BigDecimal avgStockCost = avgStock.multiply(unitCost);  // 平均库存成本
        
        // 计算周转率 = 销售成本 / 平均库存成本
        BigDecimal turnoverRate = BigDecimal.ZERO;
        if (avgStockCost.compareTo(BigDecimal.ZERO) > 0) {
            turnoverRate = totalSalesCost.divide(avgStockCost, 2, RoundingMode.HALF_UP);
        }
        
        // 计算周转天数 = 分析周期天数 / 周转率
        long periodDays = ChronoUnit.DAYS.between(periodStart, periodEnd) + 1;
        BigDecimal turnoverDays = BigDecimal.ZERO;
        if (turnoverRate.compareTo(BigDecimal.ZERO) > 0) {
            turnoverDays = BigDecimal.valueOf(periodDays)
                                    .divide(turnoverRate, 2, RoundingMode.HALF_UP);
        } else {
            turnoverDays = BigDecimal.valueOf(9999);  // 无销售视为极长周转期
        }
        
        // 距上次销售天数（模拟数据，实际应查询销售记录）
        int daysSinceLastSale = 30;  // 默认30天
        
        // 判断呆滞程度
        String stagnantLevel;
        String stagnantReason = null;
        String suggestion = null;
        BigDecimal stagnantAmount = BigDecimal.ZERO;
        
        if (daysSinceLastSale >= 180) {
            // 180天以上未销售 - 严重呆滞
            stagnantLevel = "SEVERE";
            stagnantAmount = endingStock.multiply(unitCost);
            stagnantReason = "产品过时，无市场需求";
            suggestion = "建议报损或低价处理";
        } else if (daysSinceLastSale >= 90) {
            // 90-180天未销售 - 中度呆滞
            stagnantLevel = "MEDIUM";
            stagnantAmount = endingStock.multiply(unitCost);
            stagnantReason = "销售速度远低于预期";
            stagnantReason = "季节性商品过季";
            suggestion = "建议清仓促销";
        } else if (daysSinceLastSale >= 60 || turnoverRate.compareTo(BigDecimal.valueOf(0.3)) < 0) {
            // 60-90天未销售 或 周转率低于0.3 - 轻度呆滞
            stagnantLevel = "LIGHT";
            stagnantAmount = endingStock.multiply(unitCost);
            stagnantReason = "销售速度慢于预期";
            suggestion = "建议促销或调价";
        } else {
            // 正常
            stagnantLevel = "NONE";
            suggestion = "周转正常，无需处理";
        }
        
        // 创建分析记录（商品信息字段应从商品主数据表查询，这里使用默认值）
        StockTurnoverAnalysis analysis = new StockTurnoverAnalysis();
        analysis.setLegalEntityId(legalEntityId);
        analysis.setAnalysisDate(analysisDate);
        analysis.setAnalysisPeriodStart(periodStart);
        analysis.setAnalysisPeriodEnd(periodEnd);
        analysis.setWarehouseId(stock.getWarehouseId());
        analysis.setWarehouseName("仓库" + stock.getWarehouseId());  // 简化处理
        analysis.setProductId(stock.getProductId());
        analysis.setProductCode("PROD" + String.format("%03d", stock.getProductId()));  // 简化处理
        analysis.setProductName("商品" + stock.getProductId());  // 简化处理
        analysis.setProductCategory("未分类");  // 可以从商品表关联获取
        analysis.setBeginningStock(beginningStock);
        analysis.setEndingStock(endingStock);
        analysis.setAvgStock(avgStock);
        analysis.setTotalSalesQuantity(totalSalesQuantity);
        analysis.setTotalSalesCost(totalSalesCost);
        analysis.setAvgStockCost(avgStockCost);
        analysis.setTurnoverRate(turnoverRate);
        analysis.setTurnoverDays(turnoverDays);
        analysis.setDaysSinceLastSale(daysSinceLastSale);
        analysis.setStagnantLevel(stagnantLevel);
        analysis.setStagnantAmount(stagnantAmount);
        analysis.setStagnantReason(stagnantReason);
        analysis.setSuggestion(suggestion);
        analysis.setStatus("PENDING");
        
        // 正常周转的商品标记为已完成
        if ("NONE".equals(stagnantLevel)) {
            analysis.setStatus("COMPLETED");
            analysis.setRemark("商品周转良好");
        } else {
            analysis.setRemark("需要关注销售情况");
        }
        
        return analysis;
    }
    
    @Override
    public Page<StockTurnoverAnalysis> getAnalysisPage(Integer page, Integer size, Map<String, Object> params) {
        Page<StockTurnoverAnalysis> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<StockTurnoverAnalysis> wrapper = new LambdaQueryWrapper<>();
        
        if (params.get("legalEntityId") != null) {
            wrapper.eq(StockTurnoverAnalysis::getLegalEntityId, params.get("legalEntityId"));
        }
        if (params.get("warehouseId") != null) {
            wrapper.eq(StockTurnoverAnalysis::getWarehouseId, params.get("warehouseId"));
        }
        if (params.get("status") != null) {
            wrapper.eq(StockTurnoverAnalysis::getStatus, params.get("status"));
        }
        if (params.get("stagnantLevel") != null) {
            wrapper.eq(StockTurnoverAnalysis::getStagnantLevel, params.get("stagnantLevel"));
        }
        if (params.get("productName") != null) {
            wrapper.like(StockTurnoverAnalysis::getProductName, params.get("productName"));
        }
        
        wrapper.orderByDesc(StockTurnoverAnalysis::getAnalysisDate);
        wrapper.orderByDesc(StockTurnoverAnalysis::getCreatedTime);
        
        return analysisMapper.selectPage(pageParam, wrapper);
    }
    
    @Override
    public StockTurnoverAnalysis getAnalysisById(Long id) {
        return analysisMapper.selectById(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean processStagnant(Long id, Map<String, Object> params) {
        StockTurnoverAnalysis analysis = analysisMapper.selectById(id);
        if (analysis == null) {
            throw new RuntimeException("周转分析记录不存在");
        }
        
        if (!"PENDING".equals(analysis.getStatus()) && !"PROCESSING".equals(analysis.getStatus())) {
            throw new RuntimeException("只能处理待处理或处理中状态的记录");
        }
        
        analysis.setStatus("COMPLETED");
        analysis.setProcessorId(Long.parseLong(params.getOrDefault("processorId", "1").toString()));
        analysis.setProcessorName(params.getOrDefault("processorName", "系统").toString());
        analysis.setProcessTime(LocalDateTime.now());
        analysis.setProcessResult(params.getOrDefault("processResult", "").toString());
        
        return analysisMapper.updateById(analysis) > 0;
    }
    
    @Override
    public List<StockTurnoverAnalysis> getStagnantStockList(Map<String, Object> params) {
        LambdaQueryWrapper<StockTurnoverAnalysis> wrapper = new LambdaQueryWrapper<>();
        
        if (params.get("legalEntityId") != null) {
            wrapper.eq(StockTurnoverAnalysis::getLegalEntityId, params.get("legalEntityId"));
        }
        if (params.get("warehouseId") != null) {
            wrapper.eq(StockTurnoverAnalysis::getWarehouseId, params.get("warehouseId"));
        }
        
        // 只查询呆滞库存（排除NONE）
        wrapper.ne(StockTurnoverAnalysis::getStagnantLevel, "NONE");
        
        // 只查询未处理的
        wrapper.in(StockTurnoverAnalysis::getStatus, Arrays.asList("PENDING", "PROCESSING"));
        
        // 按呆滞程度和金额排序
        wrapper.orderByAsc(StockTurnoverAnalysis::getStagnantLevel);
        wrapper.orderByDesc(StockTurnoverAnalysis::getStagnantAmount);
        
        return analysisMapper.selectList(wrapper);
    }
    
    @Override
    public Map<String, Object> getTurnoverReport(Map<String, Object> params) {
        LambdaQueryWrapper<StockTurnoverAnalysis> wrapper = new LambdaQueryWrapper<>();
        
        if (params.get("legalEntityId") != null) {
            wrapper.eq(StockTurnoverAnalysis::getLegalEntityId, params.get("legalEntityId"));
        }
        if (params.get("warehouseId") != null) {
            wrapper.eq(StockTurnoverAnalysis::getWarehouseId, params.get("warehouseId"));
        }
        
        List<StockTurnoverAnalysis> allAnalysis = analysisMapper.selectList(wrapper);
        
        Map<String, Object> report = new HashMap<>();
        report.put("totalCount", allAnalysis.size());
        
        // 统计各呆滞程度的数量
        long noneCount = allAnalysis.stream().filter(a -> "NONE".equals(a.getStagnantLevel())).count();
        long lightCount = allAnalysis.stream().filter(a -> "LIGHT".equals(a.getStagnantLevel())).count();
        long mediumCount = allAnalysis.stream().filter(a -> "MEDIUM".equals(a.getStagnantLevel())).count();
        long severeCount = allAnalysis.stream().filter(a -> "SEVERE".equals(a.getStagnantLevel())).count();
        
        report.put("normalCount", noneCount);
        report.put("lightStagnantCount", lightCount);
        report.put("mediumStagnantCount", mediumCount);
        report.put("severeStagnantCount", severeCount);
        
        // 计算总呆滞金额
        BigDecimal totalStagnantAmount = allAnalysis.stream()
                .filter(a -> !"NONE".equals(a.getStagnantLevel()))
                .map(StockTurnoverAnalysis::getStagnantAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        report.put("totalStagnantAmount", totalStagnantAmount);
        
        // 计算平均周转率
        double avgTurnoverRate = allAnalysis.stream()
                .mapToDouble(a -> a.getTurnoverRate().doubleValue())
                .average()
                .orElse(0.0);
        
        report.put("avgTurnoverRate", BigDecimal.valueOf(avgTurnoverRate).setScale(2, RoundingMode.HALF_UP));
        
        // 计算平均周转天数
        double avgTurnoverDays = allAnalysis.stream()
                .filter(a -> a.getTurnoverDays().compareTo(BigDecimal.valueOf(1000)) < 0)  // 排除异常值
                .mapToDouble(a -> a.getTurnoverDays().doubleValue())
                .average()
                .orElse(0.0);
        
        report.put("avgTurnoverDays", BigDecimal.valueOf(avgTurnoverDays).setScale(2, RoundingMode.HALF_UP));
        
        return report;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteAnalysis(Long id) {
        return analysisMapper.deleteById(id) > 0;
    }
}
