package com.platform.module.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.production.entity.ProductionOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 生产工单Mapper接口
 *
 * @author platform
 * @since 2026-01-08
 */
@Mapper
public interface ProductionOrderMapper extends BaseMapper<ProductionOrder> {
}
