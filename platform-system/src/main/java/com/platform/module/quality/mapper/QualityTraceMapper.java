package com.platform.module.quality.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.quality.entity.QualityTrace;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 质量追溯Mapper
 */
@Mapper
public interface QualityTraceMapper extends BaseMapper<QualityTrace> {
    
    /**
     * 根据批次号查询质量追溯
     */
    List<QualityTrace> selectByBatchNo(@Param("batchNo") String batchNo);
    
    /**
     * 根据商品查询质量追溯
     */
    List<QualityTrace> selectByProduct(@Param("productId") Long productId);
}
