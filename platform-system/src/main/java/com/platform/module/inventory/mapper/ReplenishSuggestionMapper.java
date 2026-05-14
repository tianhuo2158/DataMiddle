package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.ReplenishSuggestion;
import org.apache.ibatis.annotations.Mapper;

/**
 * 补货建议Mapper接口
 */
@Mapper
public interface ReplenishSuggestionMapper extends BaseMapper<ReplenishSuggestion> {
}
