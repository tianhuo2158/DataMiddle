package com.platform.module.oms.stock.sync.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.oms.stock.sync.entity.PlatformStockSyncLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 平台库存同步记录Mapper
 */
@Mapper
public interface PlatformStockSyncLogMapper extends BaseMapper<PlatformStockSyncLog> {
}
