package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.StockAlertRule;
import com.platform.module.inventory.service.StockAlertRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 库存预警规则Controller
 *
 * @author platform
 * @since 2026-02-12
 */
@Slf4j
@RestController
@RequestMapping("/inventory/alert-rule")
@Tag(name = "Stock Alert Rule", description = "库存预警规则管理")
public class StockAlertRuleController {

    @Resource
    private StockAlertRuleService alertRuleService;

    @PostMapping("/create")
    @Operation(summary = "创建预警规则")
    public Result<Void> createRule(@RequestBody StockAlertRule rule) {
        log.info("Creating alert rule: {}", rule.getRuleName());
        boolean success = alertRuleService.createRule(rule);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Alert rule created successfully");
            return result;
        }
        return Result.fail("Failed to create alert rule");
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新预警规则")
    public Result<Void> updateRule(@PathVariable Long id, @RequestBody StockAlertRule rule) {
        log.info("Updating alert rule: {}", id);
        rule.setId(id);
        boolean success = alertRuleService.updateRule(rule);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Alert rule updated successfully");
            return result;
        }
        return Result.fail("Failed to update alert rule");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除预警规则")
    public Result<Void> deleteRule(@PathVariable Long id) {
        log.info("Deleting alert rule: {}", id);
        boolean success = alertRuleService.deleteRule(id);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Alert rule deleted successfully");
            return result;
        }
        return Result.fail("Failed to delete alert rule");
    }

    @PutMapping("/{id}/toggle")
    @Operation(summary = "启用/禁用预警规则")
    public Result<Void> toggleRule(@PathVariable Long id, @RequestParam Integer enabled) {
        log.info("Toggling alert rule {} to {}", id, enabled);
        boolean success = alertRuleService.toggleRule(id, enabled);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Alert rule toggled successfully");
            return result;
        }
        return Result.fail("Failed to toggle alert rule");
    }

    @GetMapping("/list")
    @Operation(summary = "查询预警规则列表")
    public Result<IPage<StockAlertRule>> listRules(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String ruleType,
            @RequestParam(required = false) String scope,
            @RequestParam(required = false) Integer enabled) {
        log.info("Querying alert rules: page={}, size={}, type={}, scope={}, enabled={}",
                pageNum, pageSize, ruleType, scope, enabled);
        
        Page<StockAlertRule> page = new Page<>(pageNum, pageSize);
        IPage<StockAlertRule> result = alertRuleService.listRules(page, ruleType, scope, enabled);
        return Result.success("Query successful", result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询预警规则详情")
    public Result<StockAlertRule> getRuleById(@PathVariable Long id) {
        log.info("Querying alert rule: {}", id);
        StockAlertRule rule = alertRuleService.getRuleById(id);
        if (rule != null) {
            return Result.success("Query successful", rule);
        }
        return Result.fail("Alert rule not found");
    }
}
