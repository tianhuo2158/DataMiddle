package com.platform.module.quality.service;

import com.platform.module.quality.dto.NonconformingProductRequest;
import com.platform.module.quality.entity.NonconformingProduct;

import java.util.List;

/**
 * 不合格品服务接口
 */
public interface NonconformingProductService {
    
    /**
     * 创建不合格品单
     */
    String createNonconforming(NonconformingProductRequest request);
    
    /**
     * 处理决策
     * @param ncNo 不合格品单号
     * @param handleDecision 处理决策: 1-返工 2-报废 3-让步接收 4-退货
     * @param handlePerson 处理人
     */
    void makeDecision(String ncNo, Integer handleDecision, String handlePerson);
    
    /**
     * 执行处理
     */
    void executeHandle(String ncNo, String handleResult, java.math.BigDecimal handleCost);
    
    /**
     * 审核不合格品单
     */
    void auditNonconforming(String ncNo, String auditPerson, boolean pass, String reason);
    
    /**
     * 查询不合格品单详情
     */
    NonconformingProduct getByNcNo(String ncNo);
    
    /**
     * 查询不合格品单列表
     */
    List<NonconformingProduct> getNonconformingList(Long warehouseId, Integer status);
}
