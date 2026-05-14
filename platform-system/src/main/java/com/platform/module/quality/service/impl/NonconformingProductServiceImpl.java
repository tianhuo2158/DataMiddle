package com.platform.module.quality.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.mapper.BatchMapper;
import com.platform.module.quality.dto.NonconformingProductRequest;
import com.platform.module.quality.entity.NonconformingProduct;
import com.platform.module.quality.entity.QualityTrace;
import com.platform.module.quality.mapper.NonconformingProductMapper;
import com.platform.module.quality.mapper.QualityTraceMapper;
import com.platform.module.quality.service.NonconformingProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 不合格品服务实现
 */
@Slf4j
@Service
public class NonconformingProductServiceImpl implements NonconformingProductService {
    
    @Autowired
    private NonconformingProductMapper ncMapper;
    
    @Autowired
    private QualityTraceMapper traceMapper;
    
    @Autowired
    private BatchMapper batchMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createNonconforming(NonconformingProductRequest request) {
        // 1. 查询商品信息
        BatchInfo batch = null;
        if (request.getBatchNo() != null) {
            batch = batchMapper.selectOne(
                new LambdaQueryWrapper<BatchInfo>()
                    .eq(BatchInfo::getBatchNo, request.getBatchNo())
            );
        }
        
        // 2. 创建不合格品单
        NonconformingProduct nc = new NonconformingProduct();
        nc.setNcNo(generateNcNo());
        nc.setLegalEntityId(request.getLegalEntityId());
        nc.setWarehouseId(request.getWarehouseId());
        nc.setSourceType(request.getSourceType());
        nc.setSourceDocNo(request.getSourceDocNo());
        nc.setCheckNo(request.getCheckNo());
        nc.setProductId(request.getProductId());
        nc.setBatchNo(request.getBatchNo());
        nc.setNcQty(request.getNcQty());
        nc.setNcType(request.getNcType());
        nc.setNcLevel(request.getNcLevel());
        nc.setNcDescription(request.getNcDescription());
        nc.setStatus(1); // 待处理
        nc.setResponsibleDept(request.getResponsibleDept());
        nc.setResponsiblePerson(request.getResponsiblePerson());
        nc.setPhotoUrls(request.getPhotoUrls());
        nc.setRemark(request.getRemark());
        
        if (batch != null) {
            nc.setProductCode(batch.getProductCode());
            nc.setProductName(batch.getProductName());
        }
        
        ncMapper.insert(nc);
        
        // 3. 记录质量追溯
        if (request.getBatchNo() != null) {
            QualityTrace trace = new QualityTrace();
            trace.setTraceNo(generateTraceNo());
            trace.setProductId(request.getProductId());
            trace.setProductCode(nc.getProductCode());
            trace.setProductName(nc.getProductName());
            trace.setBatchNo(request.getBatchNo());
            trace.setTraceType(2); // 不合格记录
            trace.setRelatedDocType("NONCONFORMING");
            trace.setRelatedDocNo(nc.getNcNo());
            trace.setOperationType("创建不合格品单");
            trace.setQuantity(request.getNcQty());
            trace.setResult("不合格");
            trace.setOperationTime(LocalDateTime.now());
            trace.setDescription(request.getNcDescription());
            
            traceMapper.insert(trace);
        }
        
        log.info("创建不合格品单成功: {}, 数量: {}", nc.getNcNo(), request.getNcQty());
        return nc.getNcNo();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void makeDecision(String ncNo, Integer handleDecision, String handlePerson) {
        NonconformingProduct nc = getByNcNo(ncNo);
        
        if (nc.getStatus() != 1) {
            throw new BusinessException("不合格品单状态异常，无法处理");
        }
        
        nc.setHandleDecision(handleDecision);
        nc.setHandlePerson(handlePerson);
        nc.setStatus(2); // 处理中
        ncMapper.updateById(nc);
        
        // 记录质量追溯
        if (nc.getBatchNo() != null) {
            String decisionName = getDecisionName(handleDecision);
            
            QualityTrace trace = new QualityTrace();
            trace.setTraceNo(generateTraceNo());
            trace.setProductId(nc.getProductId());
            trace.setProductCode(nc.getProductCode());
            trace.setProductName(nc.getProductName());
            trace.setBatchNo(nc.getBatchNo());
            trace.setTraceType(2); // 不合格记录
            trace.setRelatedDocType("NONCONFORMING");
            trace.setRelatedDocNo(ncNo);
            trace.setOperationType("处理决策-" + decisionName);
            trace.setQuantity(nc.getNcQty());
            trace.setResult(decisionName);
            trace.setOperator(handlePerson);
            trace.setOperationTime(LocalDateTime.now());
            trace.setDescription("决定" + decisionName);
            
            traceMapper.insert(trace);
        }
        
        log.info("不合格品处理决策: {}, 决策: {}", ncNo, handleDecision);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeHandle(String ncNo, String handleResult, BigDecimal handleCost) {
        NonconformingProduct nc = getByNcNo(ncNo);
        
        if (nc.getStatus() != 2) {
            throw new BusinessException("不合格品单状态异常，无法执行处理");
        }
        
        nc.setHandleTime(LocalDateTime.now());
        nc.setHandleResult(handleResult);
        nc.setHandleCost(handleCost);
        nc.setStatus(3); // 待审核
        ncMapper.updateById(nc);
        
        // 记录质量追溯
        if (nc.getBatchNo() != null) {
            int traceType = 2; // 不合格记录
            if (nc.getHandleDecision() == 1) {
                traceType = 3; // 返工记录
            } else if (nc.getHandleDecision() == 2) {
                traceType = 4; // 报废记录
            }
            
            QualityTrace trace = new QualityTrace();
            trace.setTraceNo(generateTraceNo());
            trace.setProductId(nc.getProductId());
            trace.setProductCode(nc.getProductCode());
            trace.setProductName(nc.getProductName());
            trace.setBatchNo(nc.getBatchNo());
            trace.setTraceType(traceType);
            trace.setRelatedDocType("NONCONFORMING");
            trace.setRelatedDocNo(ncNo);
            trace.setOperationType("执行处理");
            trace.setQuantity(nc.getNcQty());
            trace.setResult(handleResult);
            trace.setOperator(nc.getHandlePerson());
            trace.setOperationTime(LocalDateTime.now());
            trace.setDescription("处理完成: " + handleResult);
            
            traceMapper.insert(trace);
        }
        
        log.info("执行不合格品处理: {}, 结果: {}", ncNo, handleResult);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditNonconforming(String ncNo, String auditPerson, boolean pass, String reason) {
        NonconformingProduct nc = getByNcNo(ncNo);
        
        if (nc.getStatus() != 3) {
            throw new BusinessException("不合格品单状态异常，无法审核");
        }
        
        if (!pass) {
            nc.setStatus(5); // 已取消
            nc.setRemark(nc.getRemark() + " [审核不通过: " + reason + "]");
        } else {
            nc.setStatus(4); // 已完成
        }
        
        nc.setAuditPerson(auditPerson);
        nc.setAuditTime(LocalDateTime.now());
        ncMapper.updateById(nc);
        
        log.info("不合格品单审核完成: {}, 审核结果: {}", ncNo, pass ? "通过" : "不通过");
    }
    
    @Override
    public NonconformingProduct getByNcNo(String ncNo) {
        NonconformingProduct nc = ncMapper.selectOne(
            new LambdaQueryWrapper<NonconformingProduct>()
                .eq(NonconformingProduct::getNcNo, ncNo)
        );
        
        if (nc == null) {
            throw new BusinessException("不合格品单不存在: " + ncNo);
        }
        
        return nc;
    }
    
    @Override
    public List<NonconformingProduct> getNonconformingList(Long warehouseId, Integer status) {
        LambdaQueryWrapper<NonconformingProduct> wrapper = new LambdaQueryWrapper<>();
        
        if (warehouseId != null) {
            wrapper.eq(NonconformingProduct::getWarehouseId, warehouseId);
        }
        
        if (status != null) {
            wrapper.eq(NonconformingProduct::getStatus, status);
        }
        
        wrapper.orderByDesc(NonconformingProduct::getCreateTime);
        
        return ncMapper.selectList(wrapper);
    }
    
    /**
     * 生成不合格品单号: NC + 年月日 + 4位流水号
     */
    private String generateNcNo() {
        String dateStr = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd"));
        long timestamp = System.currentTimeMillis() % 10000;
        return String.format("NC%s%04d", dateStr, timestamp);
    }
    
    /**
     * 生成追溯编号
     */
    private String generateTraceNo() {
        String dateStr = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd"));
        long timestamp = System.currentTimeMillis() % 10000;
        return String.format("QT%s%04d", dateStr, timestamp);
    }
    
    /**
     * 获取处理决策名称
     */
    private String getDecisionName(Integer handleDecision) {
        switch (handleDecision) {
            case 1: return "返工";
            case 2: return "报废";
            case 3: return "让步接收";
            case 4: return "退货";
            default: return "未知";
        }
    }
}
