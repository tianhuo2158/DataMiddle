package com.platform.module.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.production.entity.ProductionInbound;
import org.apache.ibatis.annotations.Mapper;

/**
 * 生产入库Mapper
 *
 * @author platform
 * @since 2026-01-10
 */
@Mapper
public interface ProductionInboundMapper extends BaseMapper<ProductionInbound> {
}
