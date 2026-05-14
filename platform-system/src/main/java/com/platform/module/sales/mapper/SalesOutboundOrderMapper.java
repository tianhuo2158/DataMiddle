package com.platform.module.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.sales.entity.SalesOutboundOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售出库单Mapper接口
 * 
 * @author AI Assistant
 * @date 2026-02-10
 */
@Mapper
public interface SalesOutboundOrderMapper extends BaseMapper<SalesOutboundOrder> {
    // MyBatis-Plus自动提供CRUD方法
}
