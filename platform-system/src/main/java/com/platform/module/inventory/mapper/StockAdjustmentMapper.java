package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.StockAdjustmentRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存调整记录Mapper
 *
 * @author platform
 * @since 2026-01-13
 */
@Mapper
public interface StockAdjustmentMapper extends BaseMapper<StockAdjustmentRecord> {
}
