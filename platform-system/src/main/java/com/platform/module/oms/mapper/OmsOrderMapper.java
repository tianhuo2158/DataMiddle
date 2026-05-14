package com.platform.module.oms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.oms.entity.OmsOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * OMS订单Mapper
 */
@Mapper
public interface OmsOrderMapper extends BaseMapper<OmsOrder> {
}
