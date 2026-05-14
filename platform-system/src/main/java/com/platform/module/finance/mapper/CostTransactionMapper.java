package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.finance.entity.CostTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 成本事务Mapper接口
 *
 * @author platform
 * @since 2026-01-15
 */
@Mapper
public interface CostTransactionMapper extends BaseMapper<CostTransaction> {

    /**
     * 汇总实际成本
     *
     * @param productId      商品ID
     * @param legalEntityId  法人主体ID
     * @param period         期间 YYYY-MM
     * @return 成本汇总
     */
    Map<String, BigDecimal> sumActualCost(@Param("productId") Long productId,
                                           @Param("legalEntityId") Long legalEntityId,
                                           @Param("period") String period);
}
