package com.platform.module.oms.stock.sync.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.oms.stock.sync.entity.PlatformProductMapping;
import org.apache.ibatis.annotations.Mapper;

/**
 * 平台商品映射Mapper
 */
@Mapper
public interface PlatformProductMappingMapper extends BaseMapper<PlatformProductMapping> {
}
