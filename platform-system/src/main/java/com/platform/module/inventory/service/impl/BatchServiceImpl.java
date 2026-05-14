package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.dto.BatchQueryDTO;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.entity.BatchTrace;
import com.platform.module.inventory.mapper.BatchMapper;
import com.platform.module.inventory.mapper.BatchTraceMapper;
import com.platform.module.inventory.service.BatchService;
import com.platform.module.inventory.vo.BatchInfoVO;
import com.platform.module.inventory.vo.BatchTraceVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 批次服务实现
 *
 * @author platform
 * @since 2026-01-07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchServiceImpl implements BatchService {

    private final BatchMapper batchMapper;
    private final BatchTraceMapper batchTraceMapper;

    @Override
    public synchronized String generateBatchNo() {
        // 生成批次号: PL + YYYYMMDD + 4位流水号
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 使用数据库序列表生成序号
        int sequence = batchMapper.getNextBatchSequence(dateStr);
        
        return String.format("PL%s%04d", dateStr, sequence);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchInfo createBatch(Long productId, String productCode, String productName,
                                  Long warehouseId, Long legalEntityId,
                                  BigDecimal inboundQty, LocalDateTime inboundDate,
                                  LocalDate productionDate, LocalDate expiryDate,
                                  Long supplierId, String purchaseOrderNo, BigDecimal unitCost) {
        
        // 生成批次号
        String batchNo = generateBatchNo();
        
        // 创建批次信息
        BatchInfo batchInfo = new BatchInfo();
        batchInfo.setBatchNo(batchNo);
        batchInfo.setProductId(productId);
        batchInfo.setProductCode(productCode);
        batchInfo.setProductName(productName);
        batchInfo.setWarehouseId(warehouseId);
        batchInfo.setLegalEntityId(legalEntityId);
        batchInfo.setInboundQty(inboundQty);
        batchInfo.setAvailableQty(inboundQty); // 初始可用量=入库量
        batchInfo.setLockedQty(BigDecimal.ZERO);
        batchInfo.setOutboundQty(BigDecimal.ZERO);
        batchInfo.setInboundDate(inboundDate);
        batchInfo.setProductionDate(productionDate);
        batchInfo.setExpiryDate(expiryDate);
        batchInfo.setSupplierId(supplierId);
        batchInfo.setPurchaseOrderNo(purchaseOrderNo);
        batchInfo.setUnitCost(unitCost);
        batchInfo.setStatus(1); // 1-正常
        
        batchMapper.insert(batchInfo);
        
        // 记录追溯
        addTrace(batchNo, 1, "采购订单", purchaseOrderNo, inboundQty, "system", "创建批次");
        
        log.info("创建批次成功: {}, 商品: {}, 数量: {}", batchNo, productName, inboundQty);
        
        return batchInfo;
    }

    @Override
    public IPage<BatchInfoVO> pageList(Page<BatchInfoVO> page, BatchQueryDTO query) {
        return batchMapper.pageList(page, query);
    }

    @Override
    public BatchInfoVO getByBatchNo(String batchNo) {
        BatchInfoVO batchInfo = batchMapper.selectByBatchNo(batchNo);
        if (batchInfo == null) {
            throw new BusinessException("批次不存在: " + batchNo);
        }
        return batchInfo;
    }

    @Override
    public List<BatchTraceVO> getTraceByBatchNo(String batchNo) {
        return batchTraceMapper.selectTraceByBatchNo(batchNo);
    }

    @Override
    public List<BatchInfoVO> getExpiringBatches(Integer days) {
        if (days == null || days <= 0) {
            days = 7; // 默认7天
        }
        return batchMapper.selectExpiringBatches(days);
    }

    @Override
    public List<BatchInfo> getAvailableBatches(Long productId, Long warehouseId, Long legalEntityId) {
        return batchMapper.selectAvailableBatches(productId, warehouseId, legalEntityId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTrace(String batchNo, Integer traceType, String docType, String docNo,
                         BigDecimal quantity, String operator, String remark) {
        
        BatchTrace trace = new BatchTrace();
        trace.setBatchNo(batchNo);
        trace.setTraceType(traceType);
        trace.setRelatedDocType(docType);
        trace.setRelatedDocNo(docNo);
        trace.setQuantity(quantity);
        trace.setOperationTime(LocalDateTime.now());
        trace.setOperator(operator);
        trace.setRemark(remark);
        
        batchTraceMapper.insert(trace);
        
        log.debug("记录批次追溯: {}, 类型: {}, 单据: {}", batchNo, traceType, docNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBatchQty(String batchNo, BigDecimal availableQty,
                                BigDecimal lockedQty, BigDecimal outboundQty) {
        
        int rows = batchMapper.updateBatchQty(batchNo, availableQty, lockedQty, outboundQty);
        
        if (rows == 0) {
            throw new BusinessException("更新批次数量失败,批次不存在: " + batchNo);
        }
        
        log.debug("更新批次数量: {}, 可用: {}, 锁定: {}, 出库: {}", 
                 batchNo, availableQty, lockedQty, outboundQty);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndUpdateExpiredBatches() {
        // 更新已过期批次状态
        LambdaUpdateWrapper<BatchInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(BatchInfo::getStatus, 3) // 3-过期
                    .lt(BatchInfo::getExpiryDate, LocalDate.now())
                    .ne(BatchInfo::getStatus, 3)
                    .isNotNull(BatchInfo::getExpiryDate);
        
        int count = batchMapper.update(null, updateWrapper);
        
        if (count > 0) {
            log.info("更新过期批次状态, 数量: {}", count);
        }
    }
}
