package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.StoreProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * 门店商品关联 Mapper
 */
@Mapper
public interface StoreProductMapper extends BaseMapper<StoreProduct> {
}
