package com.platform.module.inventory.service.impl;

import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.dto.BatchOutboundDetail;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.service.BatchService;
import com.platform.module.inventory.service.OutboundStrategyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 出库策略服务实现
 *
 * @author platform
 * @since 2026-01-07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboundStrategyServiceImpl implements OutboundStrategyService {

    private final BatchService batchService;

    @Override
    public List<BatchOutboundDetail> allocateByFIFO(Long productId, Long warehouseId, 
                                                     Long legalEntityId, BigDecimal requiredQty) {
        
        // 1. 查询所有可用批次 (已按入库日期ASC排序)
        List<BatchInfo> availableBatches = batchService.getAvailableBatches(productId, warehouseId, legalEntityId);
        
        if (availableBatches == null || availableBatches.isEmpty()) {
            throw new BusinessException("没有可用库存");
        }
        
        List<BatchOutboundDetail> details = new ArrayList<>();
        BigDecimal remainQty = requiredQty;
        
        // 2. 循环分配批次 (FIFO策略)
        for (BatchInfo batch : availableBatches) {
            if (remainQty.compareTo(BigDecimal.ZERO) <= 0) {
                break; // 已满足需求
            }
            
            // 本批次可分配数量 = min(批次可用量, 剩余需求量)
            BigDecimal allocQty = batch.getAvailableQty().min(remainQty);
            
            BatchOutboundDetail detail = new BatchOutboundDetail();
            detail.setBatchNo(batch.getBatchNo());
            detail.setQuantity(allocQty);
            detail.setUnitCost(batch.getUnitCost());
            
            details.add(detail);
            
            remainQty = remainQty.subtract(allocQty);
            
            log.debug("分配批次: {}, 数量: {}/{}, 剩余需求: {}", 
                     batch.getBatchNo(), allocQty, batch.getAvailableQty(), remainQty);
        }
        
        // 3. 检查是否满足需求
        if (remainQty.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException(String.format("库存不足,还需要: %s", remainQty));
        }
        
        log.info("FIFO分配完成, 需求: {}, 分配批次数: {}", requiredQty, details.size());
        
        return details;
    }

    @Override
    public BatchOutboundDetail allocateByBatch(String batchNo, BigDecimal quantity) {
        
        // 查询批次信息
        var batchInfo = batchService.getByBatchNo(batchNo);
        
        // 检查可用量
        if (batchInfo.getAvailableQty().compareTo(quantity) < 0) {
            throw new BusinessException(String.format("批次 %s 可用量不足, 需要: %s, 可用: %s", 
                                                     batchNo, quantity, batchInfo.getAvailableQty()));
        }
        
        BatchOutboundDetail detail = new BatchOutboundDetail();
        detail.setBatchNo(batchNo);
        detail.setQuantity(quantity);
        detail.setUnitCost(batchInfo.getUnitCost());
        
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal processOutbound(Long productId, Long warehouseId, Long legalEntityId,
                                      BigDecimal requiredQty, String docType, String docNo, String operator) {
        
        // 1. 使用FIFO策略分配批次
        List<BatchOutboundDetail> details = allocateByFIFO(productId, warehouseId, legalEntityId, requiredQty);
        
        BigDecimal totalOutQty = BigDecimal.ZERO;
        
        // 2. 执行批次出库
        for (BatchOutboundDetail detail : details) {
            String batchNo = detail.getBatchNo();
            BigDecimal qty = detail.getQuantity();
            
            // 更新批次数量: 可用量-qty, 出库量+qty
            batchService.updateBatchQty(batchNo, qty.negate(), BigDecimal.ZERO, qty);
            
            // 记录追溯
            batchService.addTrace(batchNo, 2, docType, docNo, qty, operator, "FIFO出库");
            
            totalOutQty = totalOutQty.add(qty);
            
            log.info("批次出库: {}, 数量: {}, 单据: {}", batchNo, qty, docNo);
        }
        
        log.info("完成出库, 单据: {}, 总数量: {}, 批次数: {}", docNo, totalOutQty, details.size());
        
        return totalOutQty;
    }
}
