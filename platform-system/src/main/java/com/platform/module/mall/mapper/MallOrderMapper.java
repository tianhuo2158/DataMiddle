package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MallOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商城订单Mapper接口
 */
@Mapper
public interface MallOrderMapper extends BaseMapper<MallOrder> {
}
