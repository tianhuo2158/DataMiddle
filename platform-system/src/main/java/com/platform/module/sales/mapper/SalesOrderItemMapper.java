package com.platform.module.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.sales.entity.SalesOrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单明细Mapper接口
 *
 * @author platform
 * @since 2026-01-04
 */
@Mapper
public interface SalesOrderItemMapper extends BaseMapper<SalesOrderItem> {
}
