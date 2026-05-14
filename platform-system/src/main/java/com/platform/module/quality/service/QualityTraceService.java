package com.platform.module.quality.service;

import com.platform.module.quality.entity.QualityTrace;

import java.util.List;

/**
 * 质量追溯服务接口
 */
public interface QualityTraceService {
    
    /**
     * 根据批次号查询质量追溯
     */
    List<QualityTrace> getTraceByBatchNo(String batchNo);
    
    /**
     * 根据商品查询质量追溯
     */
    List<QualityTrace> getTraceByProduct(Long productId);
    
    /**
     * 根据单据查询质量追溯
     */
    List<QualityTrace> getTraceByDoc(String docType, String docNo);
    
    /**
     * 查询质量统计
     */
    java.util.Map<String, Object> getQualityStatistics(Long warehouseId, String startDate, String endDate);
}
