package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MallCart;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface MallCartMapper extends BaseMapper<MallCart> {
}
