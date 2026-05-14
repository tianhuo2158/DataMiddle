package com.platform.module.inventory.service;

import com.platform.module.inventory.dto.BatchOutboundDetail;

import java.math.BigDecimal;
import java.util.List;

/**
 * 出库策略服务接口
 *
 * @author platform
 * @since 2026-01-07
 */
public interface OutboundStrategyService {

    /**
     * 先进先出(FIFO)策略分配批次
     * 
     * @param productId     商品ID
     * @param warehouseId   仓库ID
     * @param legalEntityId 法人主体ID
     * @param requiredQty   需求数量
     * @return 批次出库明细列表
     */
    List<BatchOutboundDetail> allocateByFIFO(Long productId, Long warehouseId, 
                                              Long legalEntityId, BigDecimal requiredQty);

    /**
     * 指定批次出库
     * 
     * @param batchNo     批次号
     * @param quantity    出库数量
     * @return 批次出库明细
     */
    BatchOutboundDetail allocateByBatch(String batchNo, BigDecimal quantity);

    /**
     * 批量出库 (按FIFO策略)
     * 执行实际的库存扣减和追溯记录
     * 
     * @param productId     商品ID
     * @param warehouseId   仓库ID
     * @param legalEntityId 法人主体ID
     * @param requiredQty   需求数量
     * @param docType       单据类型
     * @param docNo         单据号
     * @param operator      操作人
     * @return 实际出库数量
     */
    BigDecimal processOutbound(Long productId, Long warehouseId, Long legalEntityId,
                               BigDecimal requiredQty, String docType, String docNo, String operator);
}
