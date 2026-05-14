package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.ActivityProduct;
import com.platform.module.mall.entity.ActivityRule;
import com.platform.module.mall.entity.MarketingActivity;
import com.platform.module.mall.service.ActivityProductService;
import com.platform.module.mall.service.ActivityRuleService;
import com.platform.module.mall.service.MarketingActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 营销活动管理 Controller（管理端）
 */
@Slf4j
@RestController
@RequestMapping("/mall/marketing/activity")
@Tag(name = "营销活动管理", description = "活动创建、商品配置、规则设置、上下线")
public class MarketingActivityController {

    @Autowired
    private MarketingActivityService marketingActivityService;

    @Autowired
    private ActivityProductService activityProductService;

    @Autowired
    private ActivityRuleService activityRuleService;

    @GetMapping("/page")
    @Operation(summary = "分页查询活动列表")
    public Result<IPage<MarketingActivity>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        try {
            Map<String, Object> params = new java.util.HashMap<>();
            if (activityType != null) params.put("activityType", activityType);
            if (status != null) params.put("status", status);
            if (keyword != null) params.put("keyword", keyword);
            IPage<MarketingActivity> data = marketingActivityService.pageActivities(pageNum, pageSize, params);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询活动列表失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询活动详情")
    public Result<MarketingActivity> getById(@PathVariable Long id) {
        try {
            MarketingActivity activity = marketingActivityService.getById(id);
            if (activity == null) return Result.fail("活动不存在");
            return Result.success("查询成功", activity);
        } catch (Exception e) {
            log.error("查询活动详情失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/create")
    @Operation(summary = "创建活动")
    public Result<MarketingActivity> create(@RequestBody MarketingActivity activity) {
        try {
            MarketingActivity result = marketingActivityService.createActivity(activity);
            return Result.success("创建成功", result);
        } catch (Exception e) {
            log.error("创建活动失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新活动")
    public Result<Void> update(@RequestBody MarketingActivity activity) {
        try {
            marketingActivityService.updateActivity(activity);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            log.error("更新活动失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "变更活动状态（DRAFT/ACTIVE/PAUSED/ENDED）")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            marketingActivityService.changeStatus(id, status);
            return Result.success("状态更新成功", null);
        } catch (Exception e) {
            log.error("变更活动状态失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除活动")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            marketingActivityService.removeById(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除活动失败", e);
            return Result.fail(e.getMessage());
        }
    }

    // ===== 活动商品管理 =====

    @GetMapping("/{activityId}/products")
    @Operation(summary = "查询活动商品列表")
    public Result<List<ActivityProduct>> getProducts(@PathVariable Long activityId) {
        try {
            List<ActivityProduct> data = activityProductService.getByActivityId(activityId);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询活动商品失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/{activityId}/products")
    @Operation(summary = "批量设置活动商品")
    public Result<Void> setProducts(@PathVariable Long activityId,
                                    @RequestBody List<ActivityProduct> products) {
        try {
            activityProductService.batchAddProducts(activityId, products);
            return Result.success("设置成功", null);
        } catch (Exception e) {
            log.error("设置活动商品失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @DeleteMapping("/{activityId}/products/{productId}")
    @Operation(summary = "移除活动商品")
    public Result<Void> removeProduct(@PathVariable Long activityId, @PathVariable Long productId) {
        try {
            activityProductService.removeProduct(activityId, productId);
            return Result.success("移除成功", null);
        } catch (Exception e) {
            log.error("移除活动商品失败", e);
            return Result.fail(e.getMessage());
        }
    }

    // ===== 活动规则管理 =====

    @GetMapping("/{activityId}/rules")
    @Operation(summary = "查询活动规则")
    public Result<List<ActivityRule>> getRules(@PathVariable Long activityId) {
        try {
            List<ActivityRule> data = activityRuleService.getByActivityId(activityId);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询活动规则失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/{activityId}/rules")
    @Operation(summary = "批量保存活动规则")
    public Result<Void> saveRules(@PathVariable Long activityId,
                                  @RequestBody List<ActivityRule> rules) {
        try {
            activityRuleService.saveRules(activityId, rules);
            return Result.success("保存成功", null);
        } catch (Exception e) {
            log.error("保存活动规则失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/by-type/{activityType}")
    @Operation(summary = "查询指定类型的进行中活动")
    public Result<List<MarketingActivity>> getActiveByType(@PathVariable String activityType) {
        try {
            List<MarketingActivity> data = marketingActivityService.getActiveByType(activityType);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询活动失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
