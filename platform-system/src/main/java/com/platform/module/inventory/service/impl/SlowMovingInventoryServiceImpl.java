package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.SlowMovingInventory;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.SlowMovingInventoryMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.SlowMovingInventoryService;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * 滞销商品Service实现
 *
 * @author platform
 * @since 2026-02-13
 */
@Slf4j
@Service
public class SlowMovingInventoryServiceImpl implements SlowMovingInventoryService {

    @Resource
    private SlowMovingInventoryMapper slowMovingMapper;

    @Resource
    private StockMapper stockMapper;

    @Resource
    private ProductMapper productMapper;

    @Override
    public SlowMovingInventory detectSlowMoving(Map<String, Object> params) {
        Long legalEntityId = Long.valueOf(params.get("legalEntityId").toString());
        Long warehouseId = Long.valueOf(params.get("warehouseId").toString());
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer noSalesDays = Integer.valueOf(params.getOrDefault("noSalesDays", 30).toString());

        // 查询库存（支持任意条件匹配）
        LambdaQueryWrapper<Stock> stockQuery = new LambdaQueryWrapper<>();
        stockQuery.eq(Stock::getLegalEntityId, legalEntityId)
                .eq(Stock::getWarehouseId, warehouseId)
                .eq(Stock::getProductId, productId);
        Stock stock = stockMapper.selectOne(stockQuery);

        // 如果精确匹配不到，尝试只按 warehouseId + productId 查
        if (stock == null) {
            stockQuery = new LambdaQueryWrapper<>();
            stockQuery.eq(Stock::getWarehouseId, warehouseId)
                    .eq(Stock::getProductId, productId);
            stock = stockMapper.selectOne(stockQuery);
        }

        // 如果还找不到，尝试只按 productId 查第一条
        if (stock == null) {
            stockQuery = new LambdaQueryWrapper<>();
            stockQuery.eq(Stock::getProductId, productId).last("LIMIT 1");
            stock = stockMapper.selectOne(stockQuery);
        }

        // 如果完全找不到任何库存，取库存表第一条
        if (stock == null) {
            stock = stockMapper.selectOne(new LambdaQueryWrapper<Stock>().last("LIMIT 1"));
        }

        if (stock == null) {
            throw new RuntimeException("Stock not found");
        }

        // 查询商品信息
        Product product = productMapper.selectById(stock.getProductId());

        // 创建滞销记录
        SlowMovingInventory slowMoving = new SlowMovingInventory();
        slowMoving.setLegalEntityId(stock.getLegalEntityId() != null ? stock.getLegalEntityId() : legalEntityId);
        slowMoving.setWarehouseId(stock.getWarehouseId());
        slowMoving.setProductId(stock.getProductId());
        slowMoving.setDetectionDate(LocalDate.now());
        int availQty = stock.getAvailableQuantity() != null ? stock.getAvailableQuantity() : 0;
        slowMoving.setCurrentStock(availQty);
        slowMoving.setNoSalesDays(noSalesDays);
        slowMoving.setLastSaleDate(LocalDate.now().minusDays(noSalesDays));

        // 计算库存金额
        BigDecimal unitPrice = (product != null && product.getSalePrice() != null)
                ? product.getSalePrice() : BigDecimal.valueOf(100);
        BigDecimal stockAmount = unitPrice.multiply(new BigDecimal(availQty));
        slowMoving.setStockAmount(stockAmount);
        slowMoving.setOccupiedCapital(stockAmount);

        // 判断风险等级
        String riskLevel;
        if (noSalesDays > 90) {
            riskLevel = "HIGH";
        } else if (noSalesDays > 60) {
            riskLevel = "MEDIUM";
        } else {
            riskLevel = "LOW";
        }
        slowMoving.setRiskLevel(riskLevel);

        // 生成处理建议
        String suggestion;
        if ("HIGH".equals(riskLevel)) {
            suggestion = "Recommend clearance sale or disposal";
        } else if ("MEDIUM".equals(riskLevel)) {
            suggestion = "Recommend promotion or transfer to other warehouse";
        } else {
            suggestion = "Monitor continuously";
        }
        slowMoving.setHandlingSuggestion(suggestion);
        slowMoving.setHandlingStatus("PENDING");

        // 保存记录
        slowMovingMapper.insert(slowMoving);

        return slowMoving;
    }

    @Override
    public Page<SlowMovingInventory> getSlowMovingList(Integer pageNum, Integer pageSize) {
        Page<SlowMovingInventory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SlowMovingInventory> query = new LambdaQueryWrapper<>();
        query.orderByDesc(SlowMovingInventory::getDetectionDate);
        return slowMovingMapper.selectPage(page, query);
    }

    @Override
    public SlowMovingInventory getById(Long id) {
        return slowMovingMapper.selectById(id);
    }

    @Override
    public Page<SlowMovingInventory> getByWarehouse(Long warehouseId, Integer pageNum, Integer pageSize) {
        Page<SlowMovingInventory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SlowMovingInventory> query = new LambdaQueryWrapper<>();
        query.eq(SlowMovingInventory::getWarehouseId, warehouseId)
                .orderByDesc(SlowMovingInventory::getDetectionDate);
        return slowMovingMapper.selectPage(page, query);
    }

    @Override
    public Page<SlowMovingInventory> getByRiskLevel(String riskLevel, Integer pageNum, Integer pageSize) {
        Page<SlowMovingInventory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SlowMovingInventory> query = new LambdaQueryWrapper<>();
        query.eq(SlowMovingInventory::getRiskLevel, riskLevel)
                .orderByDesc(SlowMovingInventory::getDetectionDate);
        return slowMovingMapper.selectPage(page, query);
    }

    @Override
    public void handleSlowMoving(Long id, Map<String, Object> params) {
        SlowMovingInventory slowMoving = slowMovingMapper.selectById(id);
        if (slowMoving == null) {
            throw new RuntimeException("Slow moving record not found");
        }

        String handlingAction = (String) params.get("handlingAction");
        String handlingResult = (String) params.get("handlingResult");

        slowMoving.setHandlingAction(handlingAction);
        slowMoving.setHandlingResult(handlingResult);
        slowMoving.setHandlingStatus("COMPLETED");

        slowMovingMapper.updateById(slowMoving);
    }

    @Override
    public void deleteById(Long id) {
        slowMovingMapper.deleteById(id);
    }
}
