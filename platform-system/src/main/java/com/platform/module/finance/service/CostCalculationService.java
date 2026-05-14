package com.platform.module.finance.service;

import com.platform.module.finance.dto.WeightedAverageCostDTO;
import com.platform.module.finance.entity.CostTransaction;

import java.math.BigDecimal;
import java.util.List;

/**
 * 成本核算服务接口
 * 
 * 支持多种成本计算方法：
 * 1. 加权平均成本法
 * 2. FIFO先进先出法
 * 3. 移动加权平均法
 * 
 * @author system
 * @date 2026-01-15
 */
public interface CostCalculationService {

    /**
     * 计算加权平均成本
     * 
     * 公式：加权平均单价 = (期初库存金额 + 本期入库金额) / (期初库存数量 + 本期入库数量)
     * 
     * @param productCode 产品编码
     * @param warehouseCode 仓库编码
     * @param legalEntityCode 法人编码
     * @return 加权平均成本
     */
    WeightedAverageCostDTO calculateWeightedAverageCost(
        String productCode, 
        String warehouseCode, 
        String legalEntityCode
    );

    /**
     * 记录成本交易
     * 
     * @param transaction 交易记录
     */
    void recordCostTransaction(CostTransaction transaction);

    /**
     * 批量记录成本交易
     * 
     * @param transactions 交易记录列表
     */
    void batchRecordTransactions(List<CostTransaction> transactions);

    /**
     * 计算出库成本
     * 
     * 根据加权平均成本计算出库金额
     * 
     * @param productCode 产品编码
     * @param warehouseCode 仓库编码
     * @param quantity 出库数量
     * @param legalEntityCode 法人编码
     * @return 出库成本金额
     */
    BigDecimal calculateOutboundCost(
        String productCode, 
        String warehouseCode, 
        BigDecimal quantity,
        String legalEntityCode
    );

    /**
     * 获取当前库存成本
     * 
     * @param productCode 产品编码
     * @param warehouseCode 仓库编码
     * @param legalEntityCode 法人编码
     * @return 当前单位成本
     */
    BigDecimal getCurrentCost(
        String productCode, 
        String warehouseCode, 
        String legalEntityCode
    );

    /**
     * 查询成本交易历史
     * 
     * @param productCode 产品编码
     * @param warehouseCode 仓库编码
     * @param legalEntityCode 法人编码
     * @param limit 限制条数
     * @return 交易历史
     */
    List<CostTransaction> getCostTransactionHistory(
        String productCode,
        String warehouseCode,
        String legalEntityCode,
        Integer limit
    );
}
