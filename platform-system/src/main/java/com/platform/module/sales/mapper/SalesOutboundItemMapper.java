package com.platform.module.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.sales.entity.SalesOutboundItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 出库单明细Mapper接口
 * 
 * @author AI Assistant
 * @date 2026-02-10
 */
@Mapper
public interface SalesOutboundItemMapper extends BaseMapper<SalesOutboundItem> {
    // MyBatis-Plus自动提供CRUD方法
}
