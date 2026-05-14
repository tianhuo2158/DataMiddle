package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.finance.dto.AccountReceivableQueryDTO;
import com.platform.module.finance.entity.AccountReceivable;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 应收账款Mapper
 *
 * @author platform
 * @since 2026-03-27
 */
@Mapper
public interface AccountReceivableMapper extends BaseMapper<AccountReceivable> {

    /**
     * 分页查询应收账款
     */
    IPage<AccountReceivable> selectReceivablePage(Page<AccountReceivable> page,
                                                   @Param("query") AccountReceivableQueryDTO query);

    /**
     * 查询指定客户的未核销应收账款（对账用）
     */
    List<AccountReceivable> selectByCustomerId(@Param("customerId") Long customerId,
                                               @Param("legalEntityId") Long legalEntityId);
}
