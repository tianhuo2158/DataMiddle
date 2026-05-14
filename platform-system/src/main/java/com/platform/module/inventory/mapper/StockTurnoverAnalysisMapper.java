package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.StockTurnoverAnalysis;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存周转分析Mapper接口
 */
@Mapper
public interface StockTurnoverAnalysisMapper extends BaseMapper<StockTurnoverAnalysis> {
}
