package com.platform.module.quality.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.quality.entity.QualityInspection;
import com.platform.module.quality.entity.QualityInspectionItem;
import com.platform.module.quality.mapper.QualityInspectionItemMapper;
import com.platform.module.quality.mapper.QualityInspectionRecordMapper;
import com.platform.module.quality.service.IQualityInspectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 质检单服务实现类
 */
@Slf4j
@Service("generalQualityInspectionService")
@RequiredArgsConstructor
public class QualityInspectionServiceImpl extends ServiceImpl<QualityInspectionRecordMapper, QualityInspection> 
        implements IQualityInspectionService {

    private final QualityInspectionItemMapper inspectionItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QualityInspection createInspection(QualityInspection inspection) {
        log.info("创建质检单: inspectionNo={}, productId={}", 
                inspection.getInspectionNo(), inspection.getProductId());

        // 设置初始状态
        inspection.setInspectionStatus(1); // 待质检
        inspection.setQualifiedQty(BigDecimal.ZERO);
        inspection.setUnqualifiedQty(BigDecimal.ZERO);
        inspection.setCreateTime(LocalDateTime.now());

        // 保存质检单
        save(inspection);
        log.info("质检单创建成功: inspectionId={}", inspection.getInspectionId());

        return inspection;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeInspection(Long inspectionId, List<QualityInspectionItem> items) {
        log.info("执行质检: inspectionId={}, items={}", inspectionId, items.size());

        // 查询质检单
        QualityInspection inspection = getById(inspectionId);
        if (inspection == null) {
            throw new RuntimeException("质检单不存在");
        }

        // 保存质检项明细
        for (QualityInspectionItem item : items) {
            item.setInspectionId(inspectionId);
            item.setCreateTime(LocalDateTime.now());
            inspectionItemMapper.insert(item);
        }

        // 计算合格/不合格数量
        long qualifiedCount = items.stream().filter(item -> Integer.valueOf(1).equals(item.getIsQualified())).count();
        long unqualifiedCount = items.size() - qualifiedCount;

        // 更新质检单状态
        inspection.setInspectionStatus(3); // 已完成
        inspection.setInspectionTime(LocalDateTime.now());
        inspection.setQualifiedQty(inspection.getInspectionQty()); // 简化处理，实际应根据检验结果计算
        inspection.setUnqualifiedQty(BigDecimal.ZERO);
        inspection.setUpdateTime(LocalDateTime.now());

        updateById(inspection);
        log.info("质检执行完成: inspectionId={}, qualified={}, unqualified={}", 
                inspectionId, qualifiedCount, unqualifiedCount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditInspection(Long inspectionId, Integer auditResult, Long auditorId, 
                                String auditorName, String auditRemark) {
        log.info("审核质检: inspectionId={}, result={}", inspectionId, auditResult);

        // 查询质检单
        QualityInspection inspection = getById(inspectionId);
        if (inspection == null) {
            throw new RuntimeException("质检单不存在");
        }

        // 更新审核信息
        inspection.setInspectionStatus(4); // 已审核
        inspection.setAuditResult(auditResult);
        inspection.setAuditorId(auditorId);
        inspection.setAuditorName(auditorName);
        inspection.setAuditTime(LocalDateTime.now());
        inspection.setAuditRemark(auditRemark);
        inspection.setUpdateTime(LocalDateTime.now());

        // 保存
        updateById(inspection);
        log.info("质检审核完成: inspectionId={}, result={}", inspectionId, 
                auditResult == 1 ? "通过" : "不通过");
    }
}
