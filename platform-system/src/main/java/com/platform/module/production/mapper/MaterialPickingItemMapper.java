package com.platform.module.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.production.entity.MaterialPickingItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 生产领料明细Mapper接口
 *
 * @author platform
 * @since 2026-01-08
 */
@Mapper
public interface MaterialPickingItemMapper extends BaseMapper<MaterialPickingItem> {
}
