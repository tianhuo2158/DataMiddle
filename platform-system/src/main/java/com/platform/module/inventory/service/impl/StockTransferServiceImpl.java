package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.dto.TransferDetailRequest;
import com.platform.module.inventory.dto.TransferRequest;
import com.platform.module.inventory.entity.*;
import com.platform.module.inventory.mapper.*;
import com.platform.module.inventory.service.OutboundStrategyService;
import com.platform.module.inventory.service.StockTransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 库存调拨服务实现
 */
@Slf4j
@Service
public class StockTransferServiceImpl implements StockTransferService {
    
    @Autowired
    private StockTransferMapper transferMapper;
    
    @Autowired
    private StockTransferDetailMapper detailMapper;
    
    @Autowired
    private BatchMapper batchMapper;
    
    @Autowired
    private BatchTraceMapper traceMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createTransfer(TransferRequest request) {
        // 1. 参数校验
        if (request.getOutWarehouseId().equals(request.getInWarehouseId())) {
            throw new BusinessException("调出仓库和调入仓库不能相同");
        }
        
        if (request.getDetails() == null || request.getDetails().isEmpty()) {
            throw new BusinessException("调拨明细不能为空");
        }
        
        // 2. 创建调拨单主表
        StockTransfer transfer = new StockTransfer();
        transfer.setTransferNo(generateTransferNo());
        transfer.setLegalEntityId(request.getLegalEntityId());
        transfer.setOutWarehouseId(request.getOutWarehouseId());
        transfer.setInWarehouseId(request.getInWarehouseId());
        transfer.setTransferType(request.getTransferType() != null ? request.getTransferType() : 1);
        transfer.setStatus(1); // 待审核
        transfer.setApplyPerson(request.getApplyPerson());
        transfer.setApplyTime(LocalDateTime.now());
        transfer.setRemark(request.getRemark());
        
        // 3. 计算总数量和总金额
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (TransferDetailRequest detailReq : request.getDetails()) {
            totalQty = totalQty.add(detailReq.getTransferQty());
        }
        
        transfer.setTotalQty(totalQty);
        transfer.setTotalAmount(totalAmount);
        
        transferMapper.insert(transfer);
        
        // 4. 创建调拨明细
        for (TransferDetailRequest detailReq : request.getDetails()) {
            // 查询商品信息
            List<BatchInfo> batches = batchMapper.selectAvailableBatches(
                detailReq.getProductId(),
                request.getOutWarehouseId(),
                request.getLegalEntityId()
            );
            
            if (batches.isEmpty()) {
                throw new BusinessException("商品不存在或库存不足");
            }
            
            BatchInfo firstBatch = batches.get(0);
            
            StockTransferDetail detail = new StockTransferDetail();
            detail.setTransferId(transfer.getId());
            detail.setTransferNo(transfer.getTransferNo());
            detail.setProductId(detailReq.getProductId());
            detail.setProductCode(firstBatch.getProductCode());
            detail.setProductName(firstBatch.getProductName());
            detail.setTransferQty(detailReq.getTransferQty());
            detail.setOutQty(BigDecimal.ZERO);
            detail.setInQty(BigDecimal.ZERO);
            detail.setRemark(detailReq.getRemark());
            
            detailMapper.insert(detail);
        }
        
        log.info("创建调拨单成功: {}", transfer.getTransferNo());
        return transfer.getTransferNo();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditTransfer(String transferNo, String auditPerson, boolean pass, String reason) {
        StockTransfer transfer = getByTransferNo(transferNo);
        
        if (transfer.getStatus() != 1) {
            throw new BusinessException("调拨单状态异常，无法审核");
        }
        
        if (pass) {
            transfer.setStatus(2); // 已审核
        } else {
            transfer.setStatus(5); // 已取消
        }
        
        transfer.setAuditPerson(auditPerson);
        transfer.setAuditTime(LocalDateTime.now());
        if (!pass) {
            transfer.setRemark(transfer.getRemark() + " [审核不通过: " + reason + "]");
        }
        
        transferMapper.updateById(transfer);
        
        log.info("调拨单审核完成: {}, 审核结果: {}", transferNo, pass ? "通过" : "不通过");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeOut(String transferNo, String outPerson) {
        StockTransfer transfer = getByTransferNo(transferNo);
        
        if (transfer.getStatus() != 2) {
            throw new BusinessException("调拨单状态异常，无法执行调出");
        }
        
        // 查询调拨明细
        List<StockTransferDetail> details = detailMapper.selectList(
            new LambdaQueryWrapper<StockTransferDetail>()
                .eq(StockTransferDetail::getTransferId, transfer.getId())
        );
        
        // 执行调出(使用FIFO策略)
        for (StockTransferDetail detail : details) {
            // 查询可用批次
            List<BatchInfo> batches = batchMapper.selectAvailableBatches(
                detail.getProductId(),
                transfer.getOutWarehouseId(),
                transfer.getLegalEntityId()
            );
            
            // 按FIFO分配批次
            BigDecimal remainingQty = detail.getTransferQty();
            for (BatchInfo batch : batches) {
                if (remainingQty.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }
                
                BigDecimal outQty = remainingQty.min(batch.getAvailableQty());
                
                batch.setAvailableQty(batch.getAvailableQty().subtract(outQty));
                batch.setOutboundQty(batch.getOutboundQty().add(outQty));
                batchMapper.updateById(batch);
                
                // 记录批次追溯
                BatchTrace trace = new BatchTrace();
                trace.setBatchNo(batch.getBatchNo());
                trace.setTraceType(2); // 出库
                trace.setRelatedDocType("TRANSFER");
                trace.setRelatedDocNo(transferNo);
                trace.setQuantity(outQty);
                trace.setOperationTime(LocalDateTime.now());
                trace.setOperator(outPerson);
                trace.setRemark("调拨出库");
                traceMapper.insert(trace);
                
                remainingQty = remainingQty.subtract(outQty);
            }
            
            detail.setOutQty(detail.getTransferQty());
            detailMapper.updateById(detail);
        }
        
        transfer.setStatus(3); // 调出中
        transfer.setOutPerson(outPerson);
        transfer.setOutTime(LocalDateTime.now());
        transferMapper.updateById(transfer);
        
        log.info("调拨单调出完成: {}", transferNo);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeIn(String transferNo, String inPerson) {
        StockTransfer transfer = getByTransferNo(transferNo);
        
        if (transfer.getStatus() != 3) {
            throw new BusinessException("调拨单状态异常，无法执行调入");
        }
        
        // 查询调拨明细
        List<StockTransferDetail> details = detailMapper.selectList(
            new LambdaQueryWrapper<StockTransferDetail>()
                .eq(StockTransferDetail::getTransferId, transfer.getId())
        );
        
        // 执行调入(创建新批次)
        for (StockTransferDetail detail : details) {
            // 生成新批次号
            String newBatchNo = generateBatchNo();
            
            BatchInfo batch = new BatchInfo();
            batch.setBatchNo(newBatchNo);
            batch.setProductId(detail.getProductId());
            batch.setProductCode(detail.getProductCode());
            batch.setProductName(detail.getProductName());
            batch.setWarehouseId(transfer.getInWarehouseId());
            batch.setLegalEntityId(transfer.getLegalEntityId());
            batch.setInboundQty(detail.getTransferQty());
            batch.setAvailableQty(detail.getTransferQty());
            batch.setLockedQty(BigDecimal.ZERO);
            batch.setOutboundQty(BigDecimal.ZERO);
            batch.setInboundDate(LocalDateTime.now());
            batch.setStatus(1);
            batch.setRemark("调拨入库: " + transferNo);
            
            batchMapper.insert(batch);
            
            // 记录批次追溯
            BatchTrace trace = new BatchTrace();
            trace.setBatchNo(newBatchNo);
            trace.setTraceType(1); // 入库
            trace.setRelatedDocType("TRANSFER");
            trace.setRelatedDocNo(transferNo);
            trace.setQuantity(detail.getTransferQty());
            trace.setOperationTime(LocalDateTime.now());
            trace.setOperator(inPerson);
            trace.setRemark("调拨入库");
            traceMapper.insert(trace);
            
            detail.setInQty(detail.getTransferQty());
            detail.setBatchNo(newBatchNo);
            detailMapper.updateById(detail);
        }
        
        transfer.setStatus(4); // 已完成
        transfer.setInPerson(inPerson);
        transfer.setInTime(LocalDateTime.now());
        transferMapper.updateById(transfer);
        
        log.info("调拨单调入完成: {}", transferNo);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTransfer(String transferNo, String reason) {
        StockTransfer transfer = getByTransferNo(transferNo);
        
        if (transfer.getStatus() >= 3) {
            throw new BusinessException("调拨单已开始执行，无法取消");
        }
        
        transfer.setStatus(5); // 已取消
        transfer.setRemark(transfer.getRemark() + " [取消原因: " + reason + "]");
        transferMapper.updateById(transfer);
        
        log.info("调拨单已取消: {}", transferNo);
    }
    
    @Override
    public StockTransfer getByTransferNo(String transferNo) {
        StockTransfer transfer = transferMapper.selectOne(
            new LambdaQueryWrapper<StockTransfer>()
                .eq(StockTransfer::getTransferNo, transferNo)
        );
        
        if (transfer == null) {
            throw new BusinessException("调拨单不存在: " + transferNo);
        }
        
        return transfer;
    }
    
    @Override
    public List<StockTransfer> getTransferList(Long warehouseId, Integer status) {
        LambdaQueryWrapper<StockTransfer> wrapper = new LambdaQueryWrapper<>();
        
        if (warehouseId != null) {
            wrapper.and(w -> w.eq(StockTransfer::getOutWarehouseId, warehouseId)
                .or()
                .eq(StockTransfer::getInWarehouseId, warehouseId));
        }
        
        if (status != null) {
            wrapper.eq(StockTransfer::getStatus, status);
        }
        
        wrapper.orderByDesc(StockTransfer::getApplyTime);
        
        return transferMapper.selectList(wrapper);
    }
    
    /**
     * 生成调拨单号: DB + 年月日 + 4位流水号
     */
    private String generateTransferNo() {
        String dateStr = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd"));
        long timestamp = System.currentTimeMillis() % 10000;
        return String.format("DB%s%04d", dateStr, timestamp);
    }
    
    /**
     * 生成批次号
     */
    private String generateBatchNo() {
        String dateStr = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd"));
        long timestamp = System.currentTimeMillis() % 10000;
        return String.format("PL%s%04d", dateStr, timestamp);
    }
}
