package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.inventory.entity.StockAlertRule;
import com.platform.module.inventory.mapper.StockAlertRuleMapper;
import com.platform.module.inventory.service.StockAlertRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存预警规则ServiceImpl
 *
 * @author platform
 * @since 2026-02-12
 */
@Slf4j
@Service
public class StockAlertRuleServiceImpl extends ServiceImpl<StockAlertRuleMapper, StockAlertRule>
        implements StockAlertRuleService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createRule(StockAlertRule rule) {
        log.info("Creating alert rule: {}", rule.getRuleName());
        
        // 设置默认值
        if (rule.getEnabled() == null) {
            rule.setEnabled(1);
        }
        if (rule.getCheckInterval() == null) {
            rule.setCheckInterval(60); // 默认60分钟检查一次
        }
        
        return this.save(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRule(StockAlertRule rule) {
        log.info("Updating alert rule: {}", rule.getId());
        return this.updateById(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRule(Long id) {
        log.info("Deleting alert rule: {}", id);
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleRule(Long id, Integer enabled) {
        log.info("Toggling alert rule {} to {}", id, enabled);
        
        StockAlertRule rule = this.getById(id);
        if (rule == null) {
            log.error("Alert rule not found: {}", id);
            return false;
        }
        
        rule.setEnabled(enabled);
        return this.updateById(rule);
    }

    @Override
    public IPage<StockAlertRule> listRules(Page<StockAlertRule> page, String ruleType, String scope, Integer enabled) {
        LambdaQueryWrapper<StockAlertRule> wrapper = new LambdaQueryWrapper<>();
        
        if (ruleType != null && !ruleType.isEmpty()) {
            wrapper.eq(StockAlertRule::getRuleType, ruleType);
        }
        if (scope != null && !scope.isEmpty()) {
            wrapper.eq(StockAlertRule::getScope, scope);
        }
        if (enabled != null) {
            wrapper.eq(StockAlertRule::getEnabled, enabled);
        }
        
        wrapper.orderByDesc(StockAlertRule::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public List<StockAlertRule> listEnabledRules() {
        LambdaQueryWrapper<StockAlertRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockAlertRule::getEnabled, 1);
        
        // 只查询有效期内的规则
        LocalDateTime now = LocalDateTime.now();
        wrapper.and(w -> w.isNull(StockAlertRule::getEffectiveTime)
                .or()
                .le(StockAlertRule::getEffectiveTime, now));
        wrapper.and(w -> w.isNull(StockAlertRule::getExpiryTime)
                .or()
                .ge(StockAlertRule::getExpiryTime, now));
        
        return this.list(wrapper);
    }

    @Override
    public StockAlertRule getRuleById(Long id) {
        return this.getById(id);
    }
}
