package com.platform.module.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.sales.entity.PickingListItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 拣货单明细Mapper
 */
@Mapper
public interface PickingListItemMapper extends BaseMapper<PickingListItem> {
}
