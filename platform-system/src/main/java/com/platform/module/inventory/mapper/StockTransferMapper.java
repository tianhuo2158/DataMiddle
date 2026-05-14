package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.StockTransfer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存调拨Mapper
 */
@Mapper
public interface StockTransferMapper extends BaseMapper<StockTransfer> {
}
