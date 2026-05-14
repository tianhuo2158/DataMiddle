package com.platform.module.quality.service;

import com.platform.module.quality.dto.CheckResultInput;
import com.platform.module.quality.dto.QualityCheckRequest;
import com.platform.module.quality.entity.QualityCheck;

import java.util.List;

/**
 * 质检单服务接口
 */
public interface QualityCheckService {
    
    /**
     * 创建质检单
     */
    String createCheck(QualityCheckRequest request);
    
    /**
     * 开始质检
     */
    void startCheck(String checkNo);
    
    /**
     * 录入质检结果
     */
    void inputCheckResult(List<CheckResultInput> inputs);
    
    /**
     * 完成质检
     */
    void finishCheck(String checkNo);
    
    /**
     * 审核质检单
     */
    void auditCheck(String checkNo, String auditPerson, boolean pass, String reason);
    
    /**
     * 取消质检单
     */
    void cancelCheck(String checkNo, String reason);
    
    /**
     * 根据质检单号查询
     */
    QualityCheck getByCheckNo(String checkNo);
    
    /**
     * 查询质检单列表
     */
    List<QualityCheck> getCheckList(Long warehouseId, Integer checkType, Integer status);
}
