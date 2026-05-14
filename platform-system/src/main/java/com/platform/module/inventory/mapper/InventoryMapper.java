package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存Mapper接口
 *
 * @author platform
 * @since 2026-01-09
 */
@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {
}
