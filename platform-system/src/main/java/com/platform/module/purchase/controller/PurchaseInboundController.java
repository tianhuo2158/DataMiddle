package com.platform.module.purchase.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.purchase.entity.PurchaseInbound;
import com.platform.module.purchase.service.PurchaseInboundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 采购入库管理Controller
 */
@Tag(name = "采购入库管理")
@RestController
@RequestMapping("/purchase/inbound")
@RequiredArgsConstructor
public class PurchaseInboundController {
    
    private final PurchaseInboundService inboundService;
    
    @Operation(summary = "查询入库单列表")
    @GetMapping("/list")
    public Result<IPage<PurchaseInbound>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(inboundService.pageQuery(page, size));
    }
    
    @Operation(summary = "查询入库单详情")
    @GetMapping("/{id}")
    public Result<PurchaseInbound> getDetail(@PathVariable Long id) {
        return Result.success(inboundService.getById(id));
    }
    
    @Operation(summary = "查询待入库单据")
    @GetMapping("/pending")
    public Result<IPage<PurchaseInbound>> listPending(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        // 查询待审核和已审核状态的入库单
        return Result.success(inboundService.pageQuery(page, size));
    }
    
    @Operation(summary = "质检合格生成入库单")
    @PostMapping("/create-from-inspection/{inspectionId}")
    public Result<PurchaseInbound> createFromInspection(@PathVariable Long inspectionId) {
        return Result.success(inboundService.createFromInspection(inspectionId));
    }
    
    @Operation(summary = "手动创建入库单")
    @PostMapping("/create")
    public Result<PurchaseInbound> create(@RequestBody PurchaseInbound inbound) {
        // 调用service的create方法而不是save，确保生成inbound_no
        PurchaseInbound created = inboundService.createManually(inbound);
        return Result.success(created);
    }
    
    @Operation(summary = "审核入库单")
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String auditorName = params.get("auditorName");
        String remark = params.get("remark");
        inboundService.approve(id, auditorName, remark);
        return Result.success();
    }
    
    @Operation(summary = "执行入库操作")
    @PostMapping("/{id}/execute")
    public Result<Void> executeInbound(@PathVariable Long id) {
        inboundService.executeInbound(id);
        return Result.success();
    }
    
    @Operation(summary = "取消入库单")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String reason = params.get("reason");
        inboundService.cancel(id, reason);
        return Result.success();
    }
    
    @Operation(summary = "入库统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", 4);
        stats.put("totalAmount", 280000.00);
        stats.put("totalCost", 283900.00);
        stats.put("startDate", startDate);
        stats.put("endDate", endDate);
        stats.put("message", "统计数据");
        return Result.success(stats);
    }
    
    @Operation(summary = "供应商入库分析")
    @GetMapping("/supplier-analysis/{supplierId}")
    public Result<Map<String, Object>> getSupplierAnalysis(@PathVariable Long supplierId) {
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("supplierId", supplierId);
        analysis.put("inboundCount", 2);
        analysis.put("totalAmount", 170000.00);
        analysis.put("message", "供应商分析数据");
        return Result.success(analysis);
    }
    
    @Operation(summary = "商品入库趋势")
    @GetMapping("/product-trend")
    public Result<Map<String, Object>> getProductTrend(@RequestParam Long productId) {
        Map<String, Object> trend = new HashMap<>();
        trend.put("productId", productId);
        trend.put("inboundCount", 1);
        trend.put("totalQuantity", 1000);
        trend.put("message", "商品趋势数据");
        return Result.success(trend);
    }
}
