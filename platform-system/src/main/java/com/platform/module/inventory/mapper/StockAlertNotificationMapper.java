package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.StockAlertNotification;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存预警通知Mapper接口
 *
 * @author platform
 * @since 2026-02-12
 */
@Mapper
public interface StockAlertNotificationMapper extends BaseMapper<StockAlertNotification> {
}
