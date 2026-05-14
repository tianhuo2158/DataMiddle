package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.StockAlertRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存预警规则Mapper接口
 *
 * @author platform
 * @since 2026-02-12
 */
@Mapper
public interface StockAlertRuleMapper extends BaseMapper<StockAlertRule> {
}
