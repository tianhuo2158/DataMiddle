package com.platform.module.quality.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.quality.entity.QualityTrace;
import com.platform.module.quality.mapper.QualityTraceMapper;
import com.platform.module.quality.service.QualityTraceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 质量追溯服务实现
 */
@Slf4j
@Service
public class QualityTraceServiceImpl implements QualityTraceService {
    
    @Autowired
    private QualityTraceMapper traceMapper;
    
    @Override
    public List<QualityTrace> getTraceByBatchNo(String batchNo) {
        return traceMapper.selectByBatchNo(batchNo);
    }
    
    @Override
    public List<QualityTrace> getTraceByProduct(Long productId) {
        return traceMapper.selectByProduct(productId);
    }
    
    @Override
    public List<QualityTrace> getTraceByDoc(String docType, String docNo) {
        return traceMapper.selectList(
            new LambdaQueryWrapper<QualityTrace>()
                .eq(QualityTrace::getRelatedDocType, docType)
                .eq(QualityTrace::getRelatedDocNo, docNo)
                .orderByDesc(QualityTrace::getOperationTime)
        );
    }
    
    @Override
    public Map<String, Object> getQualityStatistics(Long warehouseId, String startDate, String endDate) {
        // TODO: 实现质量统计逻辑
        Map<String, Object> result = new HashMap<>();
        result.put("message", "质量统计功能待实现");
        return result;
    }
}
