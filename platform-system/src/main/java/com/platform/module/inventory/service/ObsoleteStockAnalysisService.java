package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.ObsoleteStockAnalysis;

import java.util.List;
import java.util.Map;

/**
 * 呆滞库存分析服务接口
 *
 * @author platform
 * @since 2026-02-11
 */
public interface ObsoleteStockAnalysisService {

    /**
     * 分析呆滞库存
     *
     * @return 分析结果列表
     */
    List<ObsoleteStockAnalysis> analyzeObsoleteStock();

    /**
     * 根据呆滞等级查询
     *
     * @param level 呆滞等级
     * @return 分析结果列表
     */
    List<ObsoleteStockAnalysis> getByLevel(String level);

    /**
     * 根据无销售天数查询
     *
     * @param minDays 最小天数
     * @return 分析结果列表
     */
    List<ObsoleteStockAnalysis> getByDays(Integer minDays);

    /**
     * 分页查询呆滞库存
     *
     * @param page   页码
     * @param size   每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    Page<ObsoleteStockAnalysis> getPage(Integer page, Integer size, Map<String, Object> params);

    /**
     * 根据ID查询详情
     *
     * @param id 主键
     * @return 分析结果
     */
    ObsoleteStockAnalysis getById(Long id);

    /**
     * 更新处置建议
     *
     * @param id                 主键
     * @param disposalSuggestion 处置建议
     * @return 是否成功
     */
    boolean updateDisposalSuggestion(Long id, String disposalSuggestion);
}
