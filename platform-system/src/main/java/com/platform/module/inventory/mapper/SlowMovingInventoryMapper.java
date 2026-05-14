package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.SlowMovingInventory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 滞销商品Mapper接口
 *
 * @author platform
 * @since 2026-02-13
 */
@Mapper
public interface SlowMovingInventoryMapper extends BaseMapper<SlowMovingInventory> {
}
