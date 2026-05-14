package com.platform.module.quality.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.mapper.BatchMapper;
import com.platform.module.quality.dto.CheckResultInput;
import com.platform.module.quality.dto.QualityCheckRequest;
import com.platform.module.quality.entity.QualityCheck;
import com.platform.module.quality.entity.QualityCheckDetail;
import com.platform.module.quality.entity.QualityTrace;
import com.platform.module.quality.mapper.QualityCheckDetailMapper;
import com.platform.module.quality.mapper.QualityCheckMapper;
import com.platform.module.quality.mapper.QualityTraceMapper;
import com.platform.module.quality.service.QualityCheckService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 质检单服务实现
 */
@Slf4j
@Service
public class QualityCheckServiceImpl implements QualityCheckService {
    
    @Autowired
    private QualityCheckMapper checkMapper;
    
    @Autowired
    private QualityCheckDetailMapper detailMapper;
    
    @Autowired
    private QualityTraceMapper traceMapper;
    
    @Autowired
    private BatchMapper batchMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createCheck(QualityCheckRequest request) {
        // 1. 创建质检单主表
        QualityCheck check = new QualityCheck();
        check.setCheckNo(generateCheckNo());
        check.setLegalEntityId(request.getLegalEntityId());
        check.setWarehouseId(request.getWarehouseId());
        check.setCheckType(request.getCheckType());
        check.setSourceDocType(request.getSourceDocType());
        check.setSourceDocNo(request.getSourceDocNo());
        check.setStatus(1); // 待质检
        check.setPlanCheckTime(request.getPlanCheckTime());
        check.setChecker(request.getChecker());
        check.setRemark(request.getRemark());
        check.setTotalItems(request.getItems() != null ? request.getItems().size() : 0);
        check.setCheckedItems(0);
        check.setQualifiedItems(0);
        check.setUnqualifiedItems(0);
        
        checkMapper.insert(check);
        
        // 2. 创建质检单明细
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (QualityCheckRequest.CheckItemRequest item : request.getItems()) {
                // 查询商品信息
                BatchInfo batch = null;
                if (item.getBatchNo() != null) {
                    batch = batchMapper.selectOne(
                        new LambdaQueryWrapper<BatchInfo>()
                            .eq(BatchInfo::getBatchNo, item.getBatchNo())
                    );
                }
                
                QualityCheckDetail detail = new QualityCheckDetail();
                detail.setCheckId(check.getId());
                detail.setCheckNo(check.getCheckNo());
                detail.setProductId(item.getProductId());
                
                if (batch != null) {
                    detail.setProductCode(batch.getProductCode());
                    detail.setProductName(batch.getProductName());
                    detail.setBatchNo(batch.getBatchNo());
                }
                
                detail.setCheckQty(item.getCheckQty());
                detail.setCheckStandard(item.getCheckStandard());
                detail.setCheckMethod(item.getCheckMethod());
                detail.setStatus(1); // 待检
                detail.setQualifiedQty(BigDecimal.ZERO);
                detail.setUnqualifiedQty(BigDecimal.ZERO);
                
                detailMapper.insert(detail);
            }
        }
        
        log.info("创建质检单成功: {}, 质检项目数: {}", check.getCheckNo(), check.getTotalItems());
        return check.getCheckNo();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startCheck(String checkNo) {
        QualityCheck check = getByCheckNo(checkNo);
        
        if (check.getStatus() != 1) {
            throw new BusinessException("质检单状态异常，无法开始质检");
        }
        
        check.setStatus(2); // 质检中
        check.setActualCheckTime(LocalDateTime.now());
        checkMapper.updateById(check);
        
        log.info("开始质检: {}", checkNo);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inputCheckResult(List<CheckResultInput> inputs) {
        for (CheckResultInput input : inputs) {
            QualityCheckDetail detail = detailMapper.selectById(input.getDetailId());
            
            if (detail == null) {
                throw new BusinessException("质检明细不存在: " + input.getDetailId());
            }
            
            // 更新质检结果
            detail.setSampleQty(input.getSampleQty());
            detail.setQualifiedQty(input.getQualifiedQty());
            detail.setUnqualifiedQty(input.getUnqualifiedQty());
            detail.setCheckResult(input.getCheckResult());
            detail.setDefectType(input.getDefectType());
            detail.setDefectLevel(input.getDefectLevel());
            detail.setDefectDescription(input.getDefectDescription());
            detail.setChecker(input.getChecker());
            detail.setCheckTime(LocalDateTime.now());
            detail.setPhotoUrls(input.getPhotoUrls());
            detail.setStatus(2); // 已检
            detail.setRemark(input.getRemark());
            
            detailMapper.updateById(detail);
            
            // 如果是不合格，记录质量追溯
            if (input.getCheckResult() == 2 && detail.getBatchNo() != null) {
                QualityTrace trace = new QualityTrace();
                trace.setTraceNo(generateTraceNo());
                trace.setProductId(detail.getProductId());
                trace.setProductCode(detail.getProductCode());
                trace.setProductName(detail.getProductName());
                trace.setBatchNo(detail.getBatchNo());
                trace.setTraceType(1); // 质检记录
                trace.setRelatedDocType("QUALITY_CHECK");
                trace.setRelatedDocNo(detail.getCheckNo());
                trace.setOperationType("质检不合格");
                trace.setQuantity(input.getUnqualifiedQty());
                trace.setResult("不合格");
                trace.setOperator(input.getChecker());
                trace.setOperationTime(LocalDateTime.now());
                trace.setDescription(input.getDefectDescription());
                
                traceMapper.insert(trace);
            }
        }
        
        log.info("录入质检结果: {}条", inputs.size());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishCheck(String checkNo) {
        QualityCheck check = getByCheckNo(checkNo);
        
        if (check.getStatus() != 2) {
            throw new BusinessException("质检单状态异常，无法完成质检");
        }
        
        // 查询质检明细
        List<QualityCheckDetail> details = detailMapper.selectList(
            new LambdaQueryWrapper<QualityCheckDetail>()
                .eq(QualityCheckDetail::getCheckId, check.getId())
        );
        
        // 统计质检结果
        int checkedItems = 0;
        int qualifiedItems = 0;
        int unqualifiedItems = 0;
        
        for (QualityCheckDetail detail : details) {
            if (detail.getStatus() == 2) { // 已检
                checkedItems++;
                
                if (detail.getCheckResult() != null) {
                    if (detail.getCheckResult() == 1) {
                        qualifiedItems++;
                    } else if (detail.getCheckResult() == 2) {
                        unqualifiedItems++;
                    }
                }
            }
        }
        
        // 确定整体质检结果
        Integer checkResult;
        if (unqualifiedItems == 0) {
            checkResult = 1; // 全部合格
        } else if (qualifiedItems == 0) {
            checkResult = 2; // 全部不合格
        } else {
            checkResult = 3; // 部分合格
        }
        
        // 计算质检耗时
        if (check.getActualCheckTime() != null) {
            long duration = java.time.Duration.between(
                check.getActualCheckTime(), 
                LocalDateTime.now()
            ).toMinutes();
            check.setCheckDuration((int) duration);
        }
        
        // 更新质检单统计
        check.setCheckedItems(checkedItems);
        check.setQualifiedItems(qualifiedItems);
        check.setUnqualifiedItems(unqualifiedItems);
        check.setCheckResult(checkResult);
        check.setStatus(3); // 待审核
        checkMapper.updateById(check);
        
        log.info("完成质检: {}, 合格: {}项, 不合格: {}项",
            checkNo, qualifiedItems, unqualifiedItems);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditCheck(String checkNo, String auditPerson, boolean pass, String reason) {
        QualityCheck check = getByCheckNo(checkNo);
        
        if (check.getStatus() != 3) {
            throw new BusinessException("质检单状态异常，无法审核");
        }
        
        if (!pass) {
            check.setStatus(5); // 已取消
            check.setRemark(check.getRemark() + " [审核不通过: " + reason + "]");
        } else {
            check.setStatus(4); // 已完成
            
            // 对于不合格的项目，自动创建质量追溯记录
            List<QualityCheckDetail> details = detailMapper.selectList(
                new LambdaQueryWrapper<QualityCheckDetail>()
                    .eq(QualityCheckDetail::getCheckId, check.getId())
                    .eq(QualityCheckDetail::getCheckResult, 2) // 不合格
            );
            
            for (QualityCheckDetail detail : details) {
                if (detail.getBatchNo() != null) {
                    QualityTrace trace = new QualityTrace();
                    trace.setTraceNo(generateTraceNo());
                    trace.setProductId(detail.getProductId());
                    trace.setProductCode(detail.getProductCode());
                    trace.setProductName(detail.getProductName());
                    trace.setBatchNo(detail.getBatchNo());
                    trace.setTraceType(2); // 不合格记录
                    trace.setRelatedDocType("QUALITY_CHECK");
                    trace.setRelatedDocNo(checkNo);
                    trace.setOperationType("质检审核-不合格确认");
                    trace.setQuantity(detail.getUnqualifiedQty());
                    trace.setResult("审核确认不合格");
                    trace.setOperator(auditPerson);
                    trace.setOperationTime(LocalDateTime.now());
                    trace.setDescription(detail.getDefectDescription());
                    
                    traceMapper.insert(trace);
                }
            }
        }
        
        check.setAuditPerson(auditPerson);
        check.setAuditTime(LocalDateTime.now());
        checkMapper.updateById(check);
        
        log.info("质检单审核完成: {}, 审核结果: {}", checkNo, pass ? "通过" : "不通过");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelCheck(String checkNo, String reason) {
        QualityCheck check = getByCheckNo(checkNo);
        
        if (check.getStatus() >= 4) {
            throw new BusinessException("质检单已完成，无法取消");
        }
        
        check.setStatus(5); // 已取消
        check.setRemark(check.getRemark() + " [取消原因: " + reason + "]");
        checkMapper.updateById(check);
        
        log.info("质检单已取消: {}", checkNo);
    }
    
    @Override
    public QualityCheck getByCheckNo(String checkNo) {
        QualityCheck check = checkMapper.selectOne(
            new LambdaQueryWrapper<QualityCheck>()
                .eq(QualityCheck::getCheckNo, checkNo)
        );
        
        if (check == null) {
            throw new BusinessException("质检单不存在: " + checkNo);
        }
        
        return check;
    }
    
    @Override
    public List<QualityCheck> getCheckList(Long warehouseId, Integer checkType, Integer status) {
        LambdaQueryWrapper<QualityCheck> wrapper = new LambdaQueryWrapper<>();
        
        if (warehouseId != null) {
            wrapper.eq(QualityCheck::getWarehouseId, warehouseId);
        }
        
        if (checkType != null) {
            wrapper.eq(QualityCheck::getCheckType, checkType);
        }
        
        if (status != null) {
            wrapper.eq(QualityCheck::getStatus, status);
        }
        
        wrapper.orderByDesc(QualityCheck::getCreateTime);
        
        return checkMapper.selectList(wrapper);
    }
    
    /**
     * 生成质检单号: QC + 年月日 + 4位流水号
     */
    private String generateCheckNo() {
        String dateStr = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd"));
        long timestamp = System.currentTimeMillis() % 10000;
        return String.format("QC%s%04d", dateStr, timestamp);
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
}
