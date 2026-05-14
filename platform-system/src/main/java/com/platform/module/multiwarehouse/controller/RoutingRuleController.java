package com.platform.module.multiwarehouse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.multiwarehouse.entity.StockRoutingLog;
import com.platform.module.multiwarehouse.entity.StockRoutingRule;
import com.platform.module.multiwarehouse.service.MultiWarehouseService;
import com.platform.module.multiwarehouse.vo.RoutingResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 路由规则 & 补货管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/multiwarehouse/routing-rules")
@RequiredArgsConstructor
@Tag(name = "路由规则管理", description = "前置仓/虚拟仓路由规则配置及补货触发")
public class RoutingRuleController {

    private final MultiWarehouseService multiWarehouseService;

    // ==================== 路由规则 CRUD ====================

    @GetMapping("/list")
    @Operation(summary = "查询路由规则列表")
    public Result<List<StockRoutingRule>> listRules(
            @Parameter(description = "仓库分类: FORWARD/VIRTUAL") @RequestParam(required = false) String category,
            @Parameter(description = "状态: 1=启用 0=禁用") @RequestParam(required = false) Integer status
    ) {
        List<StockRoutingRule> rules = multiWarehouseService.listRules(category, status);
        return Result.success("查询成功", rules);
    }

    @PostMapping("/save")
    @Operation(summary = "保存路由规则（新增或更新）")
    public Result<StockRoutingRule> saveRule(@RequestBody StockRoutingRule rule) {
        StockRoutingRule saved = multiWarehouseService.saveRule(rule);
        return Result.success("保存成功", saved);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除路由规则")
    public Result<Void> deleteRule(@PathVariable Long id) {
        multiWarehouseService.deleteRule(id);
        return Result.success("删除成功", null);
    }

    // ==================== 补货触发 ====================

    @PostMapping("/replenish/trigger")
    @Operation(summary = "手动触发寻源补货")
    public Result<RoutingResultVO> triggerRouting(
            @Parameter(description = "发起仓库ID") @RequestParam Long sourceWarehouseId,
            @Parameter(description = "商品ID")     @RequestParam Long productId,
            @Parameter(description = "请求数量")   @RequestParam Integer requestedQty
    ) {
        RoutingResultVO result = multiWarehouseService.triggerRouting(
                sourceWarehouseId, productId, requestedQty, "MANUAL");
        return Result.success("触发成功", result);
    }

    @PostMapping("/replenish/auto")
    @Operation(summary = "一键自动补货（全部低库存仓库）")
    public Result<String> autoRouting() {
        int count = multiWarehouseService.autoRouting();
        return Result.success("自动补货触发完成，共触发 " + count + " 条寻源请求", null);
    }

    @PostMapping("/replenish/auto/{warehouseId}")
    @Operation(summary = "触发指定仓库的自动补货")
    public Result<String> autoReplenishForWarehouse(@PathVariable Long warehouseId) {
        int count = multiWarehouseService.autoReplenishForWarehouse(warehouseId);
        return Result.success("仓库 " + warehouseId + " 自动补货触发完成，共 " + count + " 条", null);
    }

    // ==================== 寻源日志 ====================

    @GetMapping("/logs")
    @Operation(summary = "分页查询寻源日志")
    public Result<IPage<StockRoutingLog>> pageRoutingLogs(
            @RequestParam(defaultValue = "1")  int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) Long sourceWarehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String status
    ) {
        Page<StockRoutingLog> page = new Page<>(pageNum, pageSize);
        IPage<StockRoutingLog> result = multiWarehouseService.pageRoutingLogs(page, sourceWarehouseId, productId, status);
        return Result.success("查询成功", result);
    }

    @PostMapping("/logs/{logId}/approve")
    @Operation(summary = "审批补货申请")
    public Result<Void> approveRouting(
            @PathVariable Long logId,
            @RequestParam Integer approvedQty,
            @RequestParam String operator
    ) {
        multiWarehouseService.approveRouting(logId, approvedQty, operator);
        return Result.success("审批成功", null);
    }
}
