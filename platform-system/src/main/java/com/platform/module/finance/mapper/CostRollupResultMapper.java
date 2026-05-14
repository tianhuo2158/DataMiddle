package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.finance.entity.CostRollupResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 成本卷积结果Mapper接口
 *
 * @author platform
 * @since 2026-01-15
 */
@Mapper
public interface CostRollupResultMapper extends BaseMapper<CostRollupResult> {

    /**
     * 查询最新的成本卷积结果
     *
     * @param productId      商品ID
     * @param legalEntityId  法人主体ID
     * @return 成本卷积结果
     */
    CostRollupResult getLatestResult(@Param("productId") Long productId,
                                      @Param("legalEntityId") Long legalEntityId);

    /**
     * 将旧结果标记为非最新
     *
     * @param productId      商品ID
     * @param legalEntityId  法人主体ID
     */
    void markOldResultsAsNotLatest(@Param("productId") Long productId,
                                    @Param("legalEntityId") Long legalEntityId);
}
