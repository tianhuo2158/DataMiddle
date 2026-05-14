package com.platform.module.finance.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.finance.dto.WeightedAverageCostDTO;
import com.platform.module.finance.entity.CostTransaction;
import com.platform.module.finance.mapper.CostTransactionMapper;
import com.platform.module.finance.service.CostCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 成本核算服务实现类
 * 
 * 加权平均成本法实现
 * 
 * @author system
 * @date 2026-01-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CostCalculationServiceImpl extends ServiceImpl<CostTransactionMapper, CostTransaction> implements CostCalculationService {

    @Override
    public WeightedAverageCostDTO calculateWeightedAverageCost(
            String productCode, 
            String warehouseCode, 
            String legalEntityCode) {
        
        log.info("计算加权平均成本, 产品: {}, 仓库: {}, 法人: {}", productCode, warehouseCode, legalEntityCode);
        
        WeightedAverageCostDTO result = new WeightedAverageCostDTO();
        result.setProductCode(productCode);
        result.setWarehouseCode(warehouseCode);
        result.setLegalEntityCode(legalEntityCode);
        result.setCalcTime(LocalDateTime.now());
        
        // 查询所有入库和出库交易
        LambdaQueryWrapper<CostTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CostTransaction::getProductCode, productCode)
               .eq(StrUtil.isNotBlank(warehouseCode), CostTransaction::getWarehouseCode, warehouseCode)
               .eq(StrUtil.isNotBlank(legalEntityCode), CostTransaction::getLegalEntityCode, legalEntityCode)
               .orderByAsc(CostTransaction::getTransactionTime);
        
        List<CostTransaction> transactions = this.list(wrapper);
        
        if (transactions.isEmpty()) {
            log.warn("未找到成本交易记录");
            result.setWeightedAverageCost(BigDecimal.ZERO);
            return result;
        }
        
        // 计算加权平均成本
        BigDecimal totalInboundQty = BigDecimal.ZERO;
        BigDecimal totalInboundAmount = BigDecimal.ZERO;
        BigDecimal totalOutboundQty = BigDecimal.ZERO;
        BigDecimal totalOutboundAmount = BigDecimal.ZERO;
        
        for (CostTransaction txn : transactions) {
            if ("INBOUND".equals(txn.getTransactionType())) {
                totalInboundQty = totalInboundQty.add(txn.getQuantity());
                totalInboundAmount = totalInboundAmount.add(txn.getAmount());
            } else if ("OUTBOUND".equals(txn.getTransactionType())) {
                totalOutboundQty = totalOutboundQty.add(txn.getQuantity());
                totalOutboundAmount = totalOutboundAmount.add(txn.getAmount());
            }
        }
        
        // 当前库存
        BigDecimal currentQty = totalInboundQty.subtract(totalOutboundQty);
        BigDecimal currentAmount = totalInboundAmount.subtract(totalOutboundAmount);
        
        // 加权平均单位成本
        BigDecimal weightedAvgCost = BigDecimal.ZERO;
        if (totalInboundQty.compareTo(BigDecimal.ZERO) > 0) {
            weightedAvgCost = totalInboundAmount.divide(totalInboundQty, 4, RoundingMode.HALF_UP);
        }
        
        result.setInboundQuantity(totalInboundQty);
        result.setInboundAmount(totalInboundAmount);
        result.setOutboundQuantity(totalOutboundQty);
        result.setOutboundAmount(totalOutboundAmount);
        result.setCurrentQuantity(currentQty);
        result.setCurrentAmount(currentAmount);
        result.setWeightedAverageCost(weightedAvgCost);
        
        log.info("加权平均成本计算完成, 单位成本: {}", weightedAvgCost);
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordCostTransaction(CostTransaction transaction) {
        if (transaction == null) {
            throw new BusinessException("交易记录不能为空");
        }
        
        // 设置默认值
        if (transaction.getTransactionTime() == null) {
            transaction.setTransactionTime(LocalDateTime.now());
        }
        
        // 计算金额
        if (transaction.getAmount() == null && transaction.getUnitCost() != null) {
            transaction.setAmount(
                transaction.getUnitCost().multiply(transaction.getQuantity())
                    .setScale(4, RoundingMode.HALF_UP)
            );
        }
        
        boolean success = this.save(transaction);
        
        if (!success) {
            throw new BusinessException("记录成本交易失败");
        }
        
        log.info("成本交易记录成功, 产品: {}, 类型: {}, 数量: {}", 
            transaction.getProductCode(), 
            transaction.getTransactionType(), 
            transaction.getQuantity()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchRecordTransactions(List<CostTransaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            throw new BusinessException("交易记录列表不能为空");
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        for (CostTransaction txn : transactions) {
            if (txn.getTransactionTime() == null) {
                txn.setTransactionTime(now);
            }
            
            if (txn.getAmount() == null && txn.getUnitCost() != null) {
                txn.setAmount(
                    txn.getUnitCost().multiply(txn.getQuantity())
                        .setScale(4, RoundingMode.HALF_UP)
                );
            }
        }
        
        boolean success = this.saveBatch(transactions);
        
        if (!success) {
            throw new BusinessException("批量记录成本交易失败");
        }
        
        log.info("批量成本交易记录成功, 条数: {}", transactions.size());
    }

    @Override
    public BigDecimal calculateOutboundCost(
            String productCode, 
            String warehouseCode, 
            BigDecimal quantity,
            String legalEntityCode) {
        
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("出库数量必须大于0");
        }
        
        // 获取加权平均成本
        WeightedAverageCostDTO avgCost = calculateWeightedAverageCost(productCode, warehouseCode, legalEntityCode);
        
        // 计算出库金额
        BigDecimal outboundAmount = avgCost.getWeightedAverageCost()
            .multiply(quantity)
            .setScale(4, RoundingMode.HALF_UP);
        
        log.info("出库成本计算完成, 数量: {}, 单位成本: {}, 总金额: {}", 
            quantity, avgCost.getWeightedAverageCost(), outboundAmount);
        
        return outboundAmount;
    }

    @Override
    public BigDecimal getCurrentCost(
            String productCode, 
            String warehouseCode, 
            String legalEntityCode) {
        
        WeightedAverageCostDTO avgCost = calculateWeightedAverageCost(productCode, warehouseCode, legalEntityCode);
        return avgCost.getWeightedAverageCost();
    }

    @Override
    public List<CostTransaction> getCostTransactionHistory(
            String productCode,
            String warehouseCode,
            String legalEntityCode,
            Integer limit) {
        
        LambdaQueryWrapper<CostTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CostTransaction::getProductCode, productCode)
               .eq(StrUtil.isNotBlank(warehouseCode), CostTransaction::getWarehouseCode, warehouseCode)
               .eq(StrUtil.isNotBlank(legalEntityCode), CostTransaction::getLegalEntityCode, legalEntityCode)
               .orderByDesc(CostTransaction::getTransactionTime);
        
        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }
        
        return this.list(wrapper);
    }
}
