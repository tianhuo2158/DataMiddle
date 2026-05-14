package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.StockTransferDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存调拨明细Mapper
 */
@Mapper
public interface StockTransferDetailMapper extends BaseMapper<StockTransferDetail> {
}
