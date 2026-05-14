package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.InventoryCheckItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存盘点明细Mapper
 */
@Mapper
public interface InventoryCheckItemMapper extends BaseMapper<InventoryCheckItem> {
}
