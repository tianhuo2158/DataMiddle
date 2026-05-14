package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.SafetyStockAdjustmentLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 安全库存动态调整记录Mapper
 *
 * @author platform
 * @since 2026-02-11
 */
@Mapper
public interface SafetyStockAdjustmentLogMapper extends BaseMapper<SafetyStockAdjustmentLog> {
}
