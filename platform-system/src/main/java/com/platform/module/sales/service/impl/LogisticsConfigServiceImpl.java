package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.sales.entity.LogisticsConfig;
import com.platform.module.sales.mapper.LogisticsConfigMapper;
import com.platform.module.sales.service.LogisticsConfigService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 物流配置Service实现类
 *
 * @author platform
 * @since 2026-02-10
 */
@Service
public class LogisticsConfigServiceImpl extends ServiceImpl<LogisticsConfigMapper, LogisticsConfig> implements LogisticsConfigService {

    @Override
    public List<LogisticsConfig> listEnabled() {
        LambdaQueryWrapper<LogisticsConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogisticsConfig::getIsEnabled, 1);
        wrapper.orderByAsc(LogisticsConfig::getSortOrder);
        return list(wrapper);
    }

    @Override
    public LogisticsConfig getByCode(String logisticsCode) {
        LambdaQueryWrapper<LogisticsConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogisticsConfig::getLogisticsCode, logisticsCode);
        return getOne(wrapper);
    }
}
