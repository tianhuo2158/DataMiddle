package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.StockAlertLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存预警日志Mapper接口
 *
 * @author platform
 * @since 2026-02-12
 */
@Mapper
public interface StockAlertLogMapper extends BaseMapper<StockAlertLog> {
}
