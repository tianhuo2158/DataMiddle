package com.platform.module.quality.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.quality.entity.NonconformingProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * 不合格品Mapper
 */
@Mapper
public interface NonconformingProductMapper extends BaseMapper<NonconformingProduct> {
}
