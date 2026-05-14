package com.platform.module.quality.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.quality.entity.QualityInspection;
import com.platform.module.quality.entity.QualityInspectionItem;

import java.util.List;

/**
 * 质检单服务接口
 */
public interface IQualityInspectionService extends IService<QualityInspection> {

    /**
     * 创建质检单
     * @param inspection 质检单信息
     * @return 质检单
     */
    QualityInspection createInspection(QualityInspection inspection);

    /**
     * 执行质检(填写检验结果)
     * @param inspectionId 质检单ID
     * @param items 质检项明细列表
     */
    void executeInspection(Long inspectionId, List<QualityInspectionItem> items);

    /**
     * 审核质检结果
     * @param inspectionId 质检单ID
     * @param auditResult 审核结果:1通过,2不通过
     * @param auditorId 审核人ID
     * @param auditorName 审核人姓名
     * @param auditRemark 审核备注
     */
    void auditInspection(Long inspectionId, Integer auditResult, Long auditorId, String auditorName, String auditRemark);
}
