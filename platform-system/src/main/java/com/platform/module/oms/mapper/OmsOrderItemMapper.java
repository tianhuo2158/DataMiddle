package com.platform.module.oms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.oms.entity.OmsOrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * OMS订单明细Mapper
 */
@Mapper
public interface OmsOrderItemMapper extends BaseMapper<OmsOrderItem> {
}
