package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.inventory.entity.StockAlertRule;

import java.util.List;

/**
 * 库存预警规则Service接口
 *
 * @author platform
 * @since 2026-02-12
 */
public interface StockAlertRuleService extends IService<StockAlertRule> {

    /**
     * 创建预警规则
     *
     * @param rule 预警规则
     * @return 创建成功返回true
     */
    boolean createRule(StockAlertRule rule);

    /**
     * 更新预警规则
     *
     * @param rule 预警规则
     * @return 更新成功返回true
     */
    boolean updateRule(StockAlertRule rule);

    /**
     * 删除预警规则
     *
     * @param id 规则ID
     * @return 删除成功返回true
     */
    boolean deleteRule(Long id);

    /**
     * 启用/禁用规则
     *
     * @param id 规则ID
     * @param enabled 是否启用（1-启用 0-禁用）
     * @return 操作成功返回true
     */
    boolean toggleRule(Long id, Integer enabled);

    /**
     * 查询规则列表（分页）
     *
     * @param page 分页参数
     * @param ruleType 规则类型（可选）
     * @param scope 生效范围（可选）
     * @param enabled 启用状态（可选）
     * @return 规则分页列表
     */
    IPage<StockAlertRule> listRules(Page<StockAlertRule> page, String ruleType, String scope, Integer enabled);

    /**
     * 查询所有启用的规则
     *
     * @return 启用的规则列表
     */
    List<StockAlertRule> listEnabledRules();

    /**
     * 根据ID查询规则详情
     *
     * @param id 规则ID
     * @return 规则详情
     */
    StockAlertRule getRuleById(Long id);
}
