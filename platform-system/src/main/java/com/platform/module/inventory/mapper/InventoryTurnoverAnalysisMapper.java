package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.InventoryTurnoverAnalysis;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存周转率分析Mapper
 *
 * @author platform
 * @since 2026-02-11
 */
@Mapper
public interface InventoryTurnoverAnalysisMapper extends BaseMapper<InventoryTurnoverAnalysis> {
}
