package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.sales.entity.LogisticsConfig;

import java.util.List;

/**
 * 物流配置Service接口
 *
 * @author platform
 * @since 2026-02-10
 */
public interface LogisticsConfigService extends IService<LogisticsConfig> {

    /**
     * 查询所有启用的物流公司
     *
     * @return 物流公司列表
     */
    List<LogisticsConfig> listEnabled();

    /**
     * 根据物流公司编码查询配置
     *
     * @param logisticsCode 物流公司编码
     * @return 物流配置
     */
    LogisticsConfig getByCode(String logisticsCode);
}
