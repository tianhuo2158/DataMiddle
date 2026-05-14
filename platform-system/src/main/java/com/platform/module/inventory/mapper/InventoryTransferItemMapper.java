package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.InventoryTransferItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存调拨明细Mapper接口
 */
@Mapper
public interface InventoryTransferItemMapper extends BaseMapper<InventoryTransferItem> {
}
