package com.platform.module.oms.stock.sync.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.oms.stock.sync.entity.PlatformStockConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 平台库存同步配置Mapper
 */
@Mapper
public interface PlatformStockConfigMapper extends BaseMapper<PlatformStockConfig> {
}
