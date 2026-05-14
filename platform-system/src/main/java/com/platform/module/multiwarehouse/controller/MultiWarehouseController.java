package com.platform.module.multiwarehouse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.multiwarehouse.dto.SmartRoutingRequest;
import com.platform.module.multiwarehouse.dto.SmartRoutingResponse;
import com.platform.module.multiwarehouse.entity.StockRoutingLog;
import com.platform.module.multiwarehouse.entity.StockRoutingRule;
import com.platform.module.multiwarehouse.entity.WarehouseStockView;
import com.platform.module.multiwarehouse.service.MultiWarehouseService;
import com.platform.module.multiwarehouse.vo.RoutingResultVO;
import com.platform.module.multiwarehouse.vo.WarehouseStockSummaryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 多仓体系 Controller
 * 覆盖：总仓、前置仓、虚拟仓的库存查看 + 寻源路由
 */
@Tag(name = "多仓体系管理", description = "前置仓/虚拟仓/总仓库存查询 + 寻源路由")
@RestController
@RequestMapping("/inventory/multi-warehouse")
@RequiredArgsConstructor
public class MultiWarehouseController {

    private final MultiWarehouseService multiWarehouseService;

    // =====================================================================
    // 库存视图同步
    // =====================================================================

    @Operation(summary = "手动触发全量同步库存快照")
    @PostMapping("/stock/sync")
    public Result<String> syncAll() {
        multiWarehouseService.syncAllStockViews();
        return Result.success("Stock view sync triggered successfully");
    }

    // =====================================================================
    // 多仓库存查询
    // =====================================================================

    @Operation(summary = "多仓库存总览（各仓库汇总卡片）")
    @GetMapping("/stock/summary")
    public Result<List<WarehouseStockSummaryVO>> getWarehouseStockSummary(
            @Parameter(description = "仓库分类: PHYSICAL/FORWARD/VIRTUAL") @RequestParam(required = false) String category,
            @Parameter(description = "城市过滤") @RequestParam(required = false) String city,
            @Parameter(description = "所属总仓ID（查询某总仓下的所有子仓）") @RequestParam(required = false) Long parentId) {
        List<WarehouseStockSummaryVO> list = multiWarehouseService.getWarehouseStockSummary(category, city, parentId);
        return Result.success(list);
    }

    @Operation(summary = "前置仓库存明细（分页）")
    @GetMapping("/forward/stock")
    public Result<IPage<WarehouseStockView>> getForwardStock(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "20") Long size,
            @Parameter(description = "前置仓ID，不传则查全部") @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) String productName,
            @Parameter(description = "是否只显示低库存（可调拨<=阈值）") @RequestParam(required = false) Boolean lowStock) {
        Page<WarehouseStockView> page = new Page<>(current, size);
        IPage<WarehouseStockView> result = multiWarehouseService.pageStockDetail(
            page, warehouseId, "FORWARD", productCode, productName, lowStock);
        return Result.success(result);
    }

    @Operation(summary = "虚拟仓库存明细（分页）")
    @GetMapping("/virtual/stock")
    public Result<IPage<WarehouseStockView>> getVirtualStock(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "20") Long size,
            @Parameter(description = "虚拟仓ID，不传则查全部") @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) Boolean lowStock) {
        Page<WarehouseStockView> page = new Page<>(current, size);
        IPage<WarehouseStockView> result = multiWarehouseService.pageStockDetail(
            page, warehouseId, "VIRTUAL", productCode, productName, lowStock);
        return Result.success(result);
    }

    @Operation(summary = "总仓库存明细（分页）")
    @GetMapping("/main/stock")
    public Result<IPage<WarehouseStockView>> getMainStock(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "20") Long size,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) String productName) {
        Page<WarehouseStockView> page = new Page<>(current, size);
        IPage<WarehouseStockView> result = multiWarehouseService.pageStockDetail(
            page, warehouseId, "PHYSICAL", productCode, productName, false);
        return Result.success(result);
    }

    @Operation(summary = "商品全链路库存分布（总仓→前置仓→虚拟仓）")
    @GetMapping("/product/{productId}/distribution")
    public Result<List<WarehouseStockSummaryVO>> getProductDistribution(
            @PathVariable Long productId) {
        return Result.success(multiWarehouseService.getProductDistribution(productId));
    }

    // =====================================================================
    // 寻源路由
    // =====================================================================

    @Operation(summary = "手动触发寻源（前置仓/虚拟仓库存不足时调货）")
    @PostMapping("/routing/trigger")
    public Result<RoutingResultVO> triggerRouting(@RequestBody Map<String, Object> body) {
        Long sourceWarehouseId = Long.valueOf(body.get("sourceWarehouseId").toString());
        Long productId = Long.valueOf(body.get("productId").toString());
        Integer requestedQty = Integer.valueOf(body.get("requestedQty").toString());
        String triggerSource = body.getOrDefault("triggerSource", "MANUAL").toString();
        RoutingResultVO result = multiWarehouseService.triggerRouting(
            sourceWarehouseId, productId, requestedQty, triggerSource);
        return Result.success(result);
    }

    @Operation(summary = "手动执行自动寻源扫描（扫描所有低库存仓位）")
    @PostMapping("/routing/auto-scan")
    public Result<String> autoRouting() {
        int count = multiWarehouseService.autoRouting();
        return Result.success("Auto routing scan completed, created " + count + " routing requests");
    }

    @Operation(summary = "[PhaseE4] 精准触发单仓自动补货（扫描该仓所有低库存商品）",
        description = "适用于前置仓/虚拟仓。扫描 available_qty <= replenish_threshold 的商品并触发寻源")
    @PostMapping("/routing/replenish/{warehouseId}")
    public Result<String> replenishWarehouse(@PathVariable Long warehouseId) {
        int count = multiWarehouseService.autoReplenishForWarehouse(warehouseId);
        return Result.success("Warehouse replenish scan done, created " + count + " routing requests");
    }

    @Operation(summary = "审批寻源请求（审批通过后可创建调拨单）")
    @PutMapping("/routing/approve/{logId}")
    public Result<String> approveRouting(
            @PathVariable Long logId,
            @RequestParam Integer approvedQty,
            @RequestParam(defaultValue = "admin") String operator) {
        multiWarehouseService.approveRouting(logId, approvedQty, operator);
        return Result.success("Routing request approved");
    }

    @Operation(summary = "分页查询寻源日志")
    @GetMapping("/routing/logs")
    public Result<IPage<StockRoutingLog>> pageRoutingLogs(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "20") Long size,
            @RequestParam(required = false) Long sourceWarehouseId,
            @RequestParam(required = false) Long productId,
            @Parameter(description = "状态: PENDING/APPROVED/COMPLETED/REJECTED") @RequestParam(required = false) String status) {
        Page<StockRoutingLog> page = new Page<>(current, size);
        return Result.success(multiWarehouseService.pageRoutingLogs(page, sourceWarehouseId, productId, status));
    }

    // =====================================================================
    // 路由规则管理
    // =====================================================================

    @Operation(summary = "查询路由规则列表")
    @GetMapping("/routing/rules")
    public Result<List<StockRoutingRule>> listRules(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        return Result.success(multiWarehouseService.listRules(category, status));
    }

    @Operation(summary = "新增/更新路由规则")
    @PostMapping("/routing/rules")
    public Result<StockRoutingRule> saveRule(@RequestBody StockRoutingRule rule) {
        return Result.success(multiWarehouseService.saveRule(rule));
    }

    @Operation(summary = "删除路由规则")
    @DeleteMapping("/routing/rules/{id}")
    public Result<String> deleteRule(@PathVariable Long id) {
        multiWarehouseService.deleteRule(id);
        return Result.success("Routing rule deleted");
    }

    // =====================================================================
    // Phase E: 智能路由引擎（Haversine距离 + 前置仓优先 + 虚拟仓感知）
    // =====================================================================

    @Operation(summary = "[PhaseE] 智能路由：根据收货坐标自动选取最优仓库",
        description = "算法：1)优先选服务半径内距离最近的前置仓；2)前置仓缺货降级总仓；3)虚拟仓配额优先于无配额仓")
    @PostMapping("/routing/smart")
    public Result<SmartRoutingResponse> smartRoute(@RequestBody SmartRoutingRequest request) {
        SmartRoutingResponse resp = multiWarehouseService.smartRoute(request);
        return Result.success(resp);
    }

    @Operation(summary = "[PhaseE] 查询附近前置仓（按Haversine距离升序）",
        description = "传入收货地址经纬度，返回服务半径内的前置仓列表，不含库存信息")
    @GetMapping("/routing/nearby-forward")
    public Result<List<SmartRoutingResponse.WarehouseCandidate>> listNearbyForward(
            @Parameter(description = "收货地址纬度", required = true) @RequestParam double lat,
            @Parameter(description = "收货地址经度", required = true) @RequestParam double lon,
            @Parameter(description = "最大距离限制(km)，默认200km") @RequestParam(defaultValue = "200") double radiusLimit) {
        List<SmartRoutingResponse.WarehouseCandidate> list =
            multiWarehouseService.listNearbyForwardWarehouses(lat, lon, radiusLimit);
        return Result.success(list);
    }
}
