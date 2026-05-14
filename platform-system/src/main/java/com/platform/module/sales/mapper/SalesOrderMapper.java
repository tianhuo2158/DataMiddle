package com.platform.module.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.sales.entity.SalesOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单Mapper接口
 *
 * @author platform
 * @since 2026-01-04
 */
@Mapper
public interface SalesOrderMapper extends BaseMapper<SalesOrder> {
}
