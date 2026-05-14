package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.finance.entity.CostVarianceAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 成本差异分析Mapper接口
 *
 * @author platform
 * @since 2026-01-15
 */
@Mapper
public interface CostVarianceAnalysisMapper extends BaseMapper<CostVarianceAnalysis> {

    /**
     * 查询差异趋势
     *
     * @param productId      商品ID
     * @param legalEntityId  法人主体ID
     * @param startPeriod    开始期间
     * @param endPeriod      结束期间
     * @return 差异分析列表
     */
    List<CostVarianceAnalysis> getVarianceTrend(@Param("productId") Long productId,
                                                 @Param("legalEntityId") Long legalEntityId,
                                                 @Param("startPeriod") String startPeriod,
                                                 @Param("endPeriod") String endPeriod);
}
