package com.platform.module.quality.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.quality.entity.UnqualifiedProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * 不合格品记录Mapper
 */
@Mapper
public interface UnqualifiedProductMapper extends BaseMapper<UnqualifiedProduct> {
}
