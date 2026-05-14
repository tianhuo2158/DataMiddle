package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.InventoryTransfer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存调拨单Mapper接口
 */
@Mapper
public interface InventoryTransferMapper extends BaseMapper<InventoryTransfer> {
}
