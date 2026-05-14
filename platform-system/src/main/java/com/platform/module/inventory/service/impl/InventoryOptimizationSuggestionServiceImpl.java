package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.InventoryOptimizationSuggestion;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.InventoryOptimizationSuggestionMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.InventoryOptimizationSuggestionService;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 库存优化建议Service实现
 *
 * @author platform
 * @since 2026-02-13
 */
@Slf4j
@Service
public class InventoryOptimizationSuggestionServiceImpl implements InventoryOptimizationSuggestionService {

    @Resource
    private InventoryOptimizationSuggestionMapper suggestionMapper;

    @Resource
    private StockMapper stockMapper;

    @Resource
    private ProductMapper productMapper;

    @Override
    public InventoryOptimizationSuggestion generateSuggestion(Map<String, Object> params) {
        Long legalEntityId = Long.valueOf(params.get("legalEntityId").toString());
        Long warehouseId = Long.valueOf(params.get("warehouseId").toString());
        Long productId = Long.valueOf(params.get("productId").toString());

        // 查询库存（多级降级）
        LambdaQueryWrapper<Stock> stockQuery = new LambdaQueryWrapper<>();
        stockQuery.eq(Stock::getLegalEntityId, legalEntityId)
                .eq(Stock::getWarehouseId, warehouseId)
                .eq(Stock::getProductId, productId);
        Stock stock = stockMapper.selectOne(stockQuery);

        if (stock == null) {
            stockQuery = new LambdaQueryWrapper<>();
            stockQuery.eq(Stock::getWarehouseId, warehouseId)
                    .eq(Stock::getProductId, productId);
            stock = stockMapper.selectOne(stockQuery);
        }

        if (stock == null) {
            stockQuery = new LambdaQueryWrapper<>();
            stockQuery.eq(Stock::getProductId, productId).last("LIMIT 1");
            stock = stockMapper.selectOne(stockQuery);
        }

        if (stock == null) {
            stock = stockMapper.selectOne(new LambdaQueryWrapper<Stock>().last("LIMIT 1"));
        }

        if (stock == null) {
            throw new RuntimeException("Stock not found");
        }

        // 查询商品信息
        Product product = productMapper.selectById(stock.getProductId());

        // 创建优化建议
        InventoryOptimizationSuggestion suggestion = new InventoryOptimizationSuggestion();
        suggestion.setLegalEntityId(stock.getLegalEntityId() != null ? stock.getLegalEntityId() : legalEntityId);
        suggestion.setWarehouseId(stock.getWarehouseId());
        suggestion.setProductId(stock.getProductId());
        int currentStock = stock.getAvailableQuantity() != null ? stock.getAvailableQuantity() : 0;
        suggestion.setCurrentStock(currentStock);

        // 简单的优化逻辑：基于当前库存判断
        String suggestionType;
        int suggestedStock;
        String reason;
        String priority;

        if (currentStock < 50) {
            suggestionType = "INCREASE";
            suggestedStock = 200;
            reason = "Low inventory, suggest replenishment";
            priority = "HIGH";
        } else if (currentStock > 500) {
            suggestionType = "DECREASE";
            suggestedStock = 200;
            reason = "High inventory, suggest clearance";
            priority = "MEDIUM";
        } else {
            suggestionType = "MAINTAIN";
            suggestedStock = currentStock;
            reason = "Inventory level is normal";
            priority = "LOW";
        }

        suggestion.setSuggestionType(suggestionType);
        suggestion.setSuggestedStock(suggestedStock);
        suggestion.setAdjustmentQuantity(suggestedStock - currentStock);
        suggestion.setOptimizationReason(reason);
        suggestion.setPriority(priority);

        // 计算预期收益
        BigDecimal unitPrice = (product != null && product.getSalePrice() != null)
                ? product.getSalePrice() : BigDecimal.valueOf(100);
        BigDecimal expectedBenefit = unitPrice
                .multiply(new BigDecimal(Math.abs(suggestedStock - currentStock)))
                .multiply(new BigDecimal("0.1"));
        suggestion.setExpectedBenefit(expectedBenefit);

        suggestion.setImplementationStatus("PENDING");

        // 保存建议
        suggestionMapper.insert(suggestion);

        return suggestion;
    }

    @Override
    public Page<InventoryOptimizationSuggestion> getSuggestionList(Integer pageNum, Integer pageSize) {
        Page<InventoryOptimizationSuggestion> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InventoryOptimizationSuggestion> query = new LambdaQueryWrapper<>();
        query.orderByDesc(InventoryOptimizationSuggestion::getCreateTime);
        return suggestionMapper.selectPage(page, query);
    }

    @Override
    public InventoryOptimizationSuggestion getById(Long id) {
        return suggestionMapper.selectById(id);
    }

    @Override
    public Page<InventoryOptimizationSuggestion> getByType(String type, Integer pageNum, Integer pageSize) {
        Page<InventoryOptimizationSuggestion> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InventoryOptimizationSuggestion> query = new LambdaQueryWrapper<>();
        query.eq(InventoryOptimizationSuggestion::getSuggestionType, type)
                .orderByDesc(InventoryOptimizationSuggestion::getCreateTime);
        return suggestionMapper.selectPage(page, query);
    }

    @Override
    public Page<InventoryOptimizationSuggestion> getByWarehouse(Long warehouseId, Integer pageNum, Integer pageSize) {
        Page<InventoryOptimizationSuggestion> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InventoryOptimizationSuggestion> query = new LambdaQueryWrapper<>();
        query.eq(InventoryOptimizationSuggestion::getWarehouseId, warehouseId)
                .orderByDesc(InventoryOptimizationSuggestion::getCreateTime);
        return suggestionMapper.selectPage(page, query);
    }

    @Override
    public void implementSuggestion(Long id, Map<String, Object> params) {
        InventoryOptimizationSuggestion suggestion = suggestionMapper.selectById(id);
        if (suggestion == null) {
            throw new RuntimeException("Suggestion not found");
        }

        String implementationResult = (String) params.get("implementationResult");
        BigDecimal actualBenefit = new BigDecimal(params.get("actualBenefit").toString());

        suggestion.setImplementationResult(implementationResult);
        suggestion.setActualBenefit(actualBenefit);
        suggestion.setImplementationStatus("COMPLETED");

        suggestionMapper.updateById(suggestion);
    }

    @Override
    public void deleteById(Long id) {
        suggestionMapper.deleteById(id);
    }
}
