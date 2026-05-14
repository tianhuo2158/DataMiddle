package com.platform.module.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.production.entity.MaterialPicking;
import org.apache.ibatis.annotations.Mapper;

/**
 * 生产领料单Mapper接口
 *
 * @author platform
 * @since 2026-01-08
 */
@Mapper
public interface MaterialPickingMapper extends BaseMapper<MaterialPicking> {
}
