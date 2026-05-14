package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.ReplenishSuggestion;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.ReplenishSuggestionMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.ReplenishSuggestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 补货建议服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReplenishSuggestionServiceImpl implements ReplenishSuggestionService {
    
    private final ReplenishSuggestionMapper suggestionMapper;
    private final StockMapper stockMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer generateSuggestions(Map<String, Object> params) {
        Long legalEntityId = Long.parseLong(params.getOrDefault("legalEntityId", "1").toString());
        Long warehouseId = params.get("warehouseId") != null ? 
                          Long.parseLong(params.get("warehouseId").toString()) : null;
        
        log.info("开始生成补货建议 - 法人主体ID: {}, 仓库ID: {}", legalEntityId, warehouseId);
        
        // 查询需要补货的库存记录
        LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Stock::getLegalEntityId, legalEntityId);
        if (warehouseId != null) {
            wrapper.eq(Stock::getWarehouseId, warehouseId);
        }
        
        List<Stock> stockList = stockMapper.selectList(wrapper);
        log.info("查询到库存记录数: {}", stockList.size());
        
        int generatedCount = 0;
        LocalDate today = LocalDate.now();
        String suggestionNoPrefix = "RS" + today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询当天已生成的最大序号
        LambdaQueryWrapper<ReplenishSuggestion> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.likeRight(ReplenishSuggestion::getSuggestionNo, suggestionNoPrefix);
        countWrapper.orderByDesc(ReplenishSuggestion::getSuggestionNo);
        countWrapper.last("LIMIT 1");
        ReplenishSuggestion lastSuggestion = suggestionMapper.selectOne(countWrapper);
        
        int sequence = 1;
        if (lastSuggestion != null && lastSuggestion.getSuggestionNo() != null) {
            String lastNo = lastSuggestion.getSuggestionNo();
            if (lastNo.length() > suggestionNoPrefix.length()) {
                try {
                    sequence = Integer.parseInt(lastNo.substring(suggestionNoPrefix.length())) + 1;
                } catch (NumberFormatException e) {
                    log.warn("解析序号失败: {}", lastNo);
                }
            }
        }
        
        for (Stock stock : stockList) {
            // 核心算法：判断是否需要补货
            ReplenishSuggestion suggestion = calculateReplenishSuggestion(stock, legalEntityId, today);
            
            if (suggestion != null) {
                // 生成建议单号
                String suggestionNo = suggestionNoPrefix + String.format("%03d", sequence++);
                suggestion.setSuggestionNo(suggestionNo);
                suggestion.setCreatedTime(LocalDateTime.now());
                
                suggestionMapper.insert(suggestion);
                generatedCount++;
                
                log.info("生成补货建议 - 单号: {}, 商品ID: {}, 建议数量: {}", 
                        suggestionNo, stock.getProductId(), suggestion.getSuggestQuantity());
            }
        }
        
        log.info("补货建议生成完成 - 共生成 {} 条建议", generatedCount);
        return generatedCount;
    }
    
    /**
     * 核心算法：计算补货建议
     */
    private ReplenishSuggestion calculateReplenishSuggestion(Stock stock, Long legalEntityId, LocalDate today) {
        BigDecimal currentStock = stock.getAvailableQuantity() != null ? 
                                 BigDecimal.valueOf(stock.getAvailableQuantity()) : BigDecimal.ZERO;
        // 模拟安全库存和最大库存（实际应从商品主数据或库存配置表查询）
        BigDecimal safeStock = BigDecimal.valueOf(50);  // 默认安全库存50
        BigDecimal maxStock = BigDecimal.valueOf(200);  // 默认最大库存200
        
        // 如果未设置最大库存或安全库存，跳过
        if (maxStock.compareTo(BigDecimal.ZERO) <= 0 || safeStock.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        
        // 如果当前库存 >= 最大库存，不需要补货
        if (currentStock.compareTo(maxStock) >= 0) {
            return null;
        }
        
        // 计算日均销量（简化版：这里可以从销售历史表查询）
        BigDecimal dailyAvgSales = BigDecimal.valueOf(10); // 默认日均10
        
        // 采购提前期（默认7天）
        int leadTimeDays = 7;
        
        // 计算建议补货量 = 最大库存 - 当前库存
        BigDecimal suggestQuantity = maxStock.subtract(currentStock);
        
        // 计算金额（模拟单价，实际应从商品主数据查询）
        BigDecimal unitCost = BigDecimal.valueOf(50);  // 默认单价50元
        BigDecimal suggestAmount = suggestQuantity.multiply(unitCost).setScale(2, RoundingMode.HALF_UP);
        
        // 计算缺货风险（天数）
        int stockOutRisk = 0;
        if (dailyAvgSales.compareTo(BigDecimal.ZERO) > 0) {
            stockOutRisk = currentStock.divide(dailyAvgSales, 0, RoundingMode.DOWN).intValue();
        }
        
        // 计算紧急程度
        String urgencyLevel;
        if (currentStock.compareTo(safeStock) < 0 || stockOutRisk < leadTimeDays) {
            urgencyLevel = "URGENT";  // 紧急：已低于安全库存或即将缺货
        } else if (currentStock.compareTo(safeStock.multiply(BigDecimal.valueOf(1.5))) < 0) {
            urgencyLevel = "HIGH";    // 高：接近安全库存
        } else if (currentStock.compareTo(maxStock.multiply(BigDecimal.valueOf(0.7))) < 0) {
            urgencyLevel = "NORMAL";  // 正常：低于最大库存的70%
        } else {
            urgencyLevel = "LOW";     // 低：库存充足
        }
        
        // 只生成紧急、高优先级和正常的建议
        if ("LOW".equals(urgencyLevel)) {
            return null;
        }
        
        // 创建建议记录（商品信息字段应从商品主数据表查询，这里使用默认值）
        ReplenishSuggestion suggestion = new ReplenishSuggestion();
        suggestion.setLegalEntityId(legalEntityId);
        suggestion.setSuggestionDate(today);
        suggestion.setWarehouseId(stock.getWarehouseId());
        suggestion.setWarehouseName("仓库" + stock.getWarehouseId());  // 简化处理
        suggestion.setProductId(stock.getProductId());
        suggestion.setProductCode("PROD" + String.format("%03d", stock.getProductId()));  // 简化处理
        suggestion.setProductName("商品" + stock.getProductId());  // 简化处理
        suggestion.setProductSpec("规格");  // 简化处理
        suggestion.setProductUnit("件");  // 简化处理
        suggestion.setCurrentStock(currentStock);
        suggestion.setSafeStock(safeStock);
        suggestion.setMaxStock(maxStock);
        suggestion.setDailyAvgSales(dailyAvgSales);
        suggestion.setLeadTimeDays(leadTimeDays);
        suggestion.setSuggestQuantity(suggestQuantity);
        suggestion.setSuggestAmount(suggestAmount);
        suggestion.setUnitCost(unitCost);
        suggestion.setUrgencyLevel(urgencyLevel);
        suggestion.setStockOutRisk(stockOutRisk);
        suggestion.setStatus("PENDING");
        
        // 根据紧急程度设置备注
        if ("URGENT".equals(urgencyLevel)) {
            suggestion.setRemark("库存即将耗尽，建议紧急补货");
        } else if ("HIGH".equals(urgencyLevel)) {
            suggestion.setRemark("当前库存低于安全库存");
        } else {
            suggestion.setRemark("正常补货建议");
        }
        
        return suggestion;
    }
    
    @Override
    public Page<ReplenishSuggestion> getSuggestionPage(Integer page, Integer size, Map<String, Object> params) {
        Page<ReplenishSuggestion> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ReplenishSuggestion> wrapper = new LambdaQueryWrapper<>();
        
        if (params.get("legalEntityId") != null) {
            wrapper.eq(ReplenishSuggestion::getLegalEntityId, params.get("legalEntityId"));
        }
        if (params.get("warehouseId") != null) {
            wrapper.eq(ReplenishSuggestion::getWarehouseId, params.get("warehouseId"));
        }
        if (params.get("status") != null) {
            wrapper.eq(ReplenishSuggestion::getStatus, params.get("status"));
        }
        if (params.get("urgencyLevel") != null) {
            wrapper.eq(ReplenishSuggestion::getUrgencyLevel, params.get("urgencyLevel"));
        }
        if (params.get("productName") != null) {
            wrapper.like(ReplenishSuggestion::getProductName, params.get("productName"));
        }
        
        wrapper.orderByDesc(ReplenishSuggestion::getSuggestionDate);
        wrapper.orderByDesc(ReplenishSuggestion::getCreatedTime);
        
        return suggestionMapper.selectPage(pageParam, wrapper);
    }
    
    @Override
    public ReplenishSuggestion getSuggestionById(Long id) {
        return suggestionMapper.selectById(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean adoptSuggestion(Long id, Map<String, Object> params) {
        ReplenishSuggestion suggestion = suggestionMapper.selectById(id);
        if (suggestion == null) {
            throw new RuntimeException("补货建议不存在");
        }
        
        if (!"PENDING".equals(suggestion.getStatus())) {
            throw new RuntimeException("只能采纳待处理状态的建议");
        }
        
        suggestion.setStatus("ADOPTED");
        suggestion.setAdoptedBy(Long.parseLong(params.getOrDefault("adoptedBy", "1").toString()));
        suggestion.setAdoptedName(params.getOrDefault("adoptedName", "系统").toString());
        suggestion.setAdoptedTime(LocalDateTime.now());
        
        if (params.get("purchaseOrderNo") != null) {
            suggestion.setPurchaseOrderNo(params.get("purchaseOrderNo").toString());
        }
        
        return suggestionMapper.updateById(suggestion) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean ignoreSuggestion(Long id, Map<String, Object> params) {
        ReplenishSuggestion suggestion = suggestionMapper.selectById(id);
        if (suggestion == null) {
            throw new RuntimeException("补货建议不存在");
        }
        
        if (!"PENDING".equals(suggestion.getStatus())) {
            throw new RuntimeException("只能忽略待处理状态的建议");
        }
        
        suggestion.setStatus("IGNORED");
        suggestion.setIgnoredBy(Long.parseLong(params.getOrDefault("ignoredBy", "1").toString()));
        suggestion.setIgnoredName(params.getOrDefault("ignoredName", "系统").toString());
        suggestion.setIgnoredTime(LocalDateTime.now());
        suggestion.setIgnoredReason(params.getOrDefault("ignoredReason", "").toString());
        
        return suggestionMapper.updateById(suggestion) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer batchAdoptSuggestions(List<Long> ids, Map<String, Object> params) {
        int count = 0;
        for (Long id : ids) {
            try {
                if (adoptSuggestion(id, params)) {
                    count++;
                }
            } catch (Exception e) {
                log.warn("批量采纳失败 - ID: {}, 原因: {}", id, e.getMessage());
            }
        }
        return count;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteSuggestion(Long id) {
        return suggestionMapper.deleteById(id) > 0;
    }
    
    @Override
    public Map<String, Object> getSuggestionStatistics(Map<String, Object> params) {
        LambdaQueryWrapper<ReplenishSuggestion> wrapper = new LambdaQueryWrapper<>();
        
        if (params.get("legalEntityId") != null) {
            wrapper.eq(ReplenishSuggestion::getLegalEntityId, params.get("legalEntityId"));
        }
        if (params.get("warehouseId") != null) {
            wrapper.eq(ReplenishSuggestion::getWarehouseId, params.get("warehouseId"));
        }
        
        List<ReplenishSuggestion> allSuggestions = suggestionMapper.selectList(wrapper);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", allSuggestions.size());
        
        long pendingCount = allSuggestions.stream().filter(s -> "PENDING".equals(s.getStatus())).count();
        long adoptedCount = allSuggestions.stream().filter(s -> "ADOPTED".equals(s.getStatus())).count();
        long ignoredCount = allSuggestions.stream().filter(s -> "IGNORED".equals(s.getStatus())).count();
        
        statistics.put("pendingCount", pendingCount);
        statistics.put("adoptedCount", adoptedCount);
        statistics.put("ignoredCount", ignoredCount);
        
        long urgentCount = allSuggestions.stream().filter(s -> "URGENT".equals(s.getUrgencyLevel())).count();
        long highCount = allSuggestions.stream().filter(s -> "HIGH".equals(s.getUrgencyLevel())).count();
        
        statistics.put("urgentCount", urgentCount);
        statistics.put("highCount", highCount);
        
        BigDecimal totalAmount = allSuggestions.stream()
                .filter(s -> "PENDING".equals(s.getStatus()))
                .map(ReplenishSuggestion::getSuggestAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        statistics.put("totalAmount", totalAmount);
        
        return statistics;
    }
}
