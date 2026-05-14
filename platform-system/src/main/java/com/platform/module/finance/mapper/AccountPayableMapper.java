package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.finance.dto.AccountPayableQueryDTO;
import com.platform.module.finance.entity.AccountPayable;
import com.platform.module.finance.vo.PayableAgingVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 应付账款Mapper接口
 *
 * @author platform
 * @since 2026-03-23
 */
@Mapper
public interface AccountPayableMapper extends BaseMapper<AccountPayable> {

    /**
     * 分页查询应付账款
     */
    IPage<AccountPayable> selectPayablePage(Page<AccountPayable> page,
                                             @Param("query") AccountPayableQueryDTO query);

    /**
     * 账龄分析（按供应商汇总）
     */
    List<PayableAgingVO> selectAgingAnalysis(@Param("legalEntityId") Long legalEntityId);

    /**
     * 更新逾期状态
     */
    int updateOverdueStatus();

    /**
     * 统计供应商未付总额
     */
    java.math.BigDecimal sumUnpaidBySupplierId(@Param("supplierId") Long supplierId);
}
