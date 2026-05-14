package com.platform.module.gift.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.gift.entity.GiftDeductionLog;
import com.platform.module.gift.entity.GiftQuotaAllocation;
import com.platform.module.gift.service.GiftQuotaService;
import com.platform.module.gift.vo.BundleDeductionVO;
import com.platform.module.gift.vo.GiftQuotaSummaryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "赠品配额管理")
@RestController
@RequestMapping("/gift/quota")
@RequiredArgsConstructor
public class GiftQuotaController {

    private final GiftQuotaService giftQuotaService;

    // ── 配额查询 ──────────────────────────────────────────────────

    @Operation(summary = "分页查询赠品配额列表")
    @GetMapping("/page")
    public Result<IPage<GiftQuotaAllocation>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String channelTag,
            @RequestParam(required = false) Integer status) {
        return Result.success("ok", giftQuotaService.pageAlloc(
                pageNum, pageSize, warehouseId, productId, activityType, channelTag, status));
    }

    @Operation(summary = "配额详情")
    @GetMapping("/{allocId}")
    public Result<GiftQuotaAllocation> detail(@PathVariable Long allocId) {
        return Result.success("ok", giftQuotaService.getAllocDetail(allocId));
    }

    @Operation(summary = "各渠道配额使用率汇总（虚拟仓大屏用）")
    @GetMapping("/summary/by-channel")
    public Result<List<GiftQuotaSummaryVO>> summaryByChannel() {
        return Result.success("ok", giftQuotaService.summarizeByChannel());
    }

    @Operation(summary = "查询某商品在某渠道的可用配额")
    @GetMapping("/available")
    public Result<Integer> available(
            @RequestParam Long productId,
            @RequestParam String channelTag) {
        return Result.success("ok", giftQuotaService.getAvailableQuota(productId, channelTag));
    }

    // ── 配额管理 ──────────────────────────────────────────────────

    @Operation(summary = "创建赠品配额分配")
    @PostMapping("/create")
    public Result<GiftQuotaAllocation> create(@RequestBody GiftQuotaAllocation alloc) {
        return Result.success("Created successfully", giftQuotaService.createAlloc(alloc));
    }

    @Operation(summary = "追加配额（总仓补货后追加）")
    @PostMapping("/{allocId}/add-quota")
    public Result<Void> addQuota(
            @PathVariable Long allocId,
            @RequestParam int addQty,
            @RequestParam(defaultValue = "system") String operator,
            @RequestParam(required = false) String remark) {
        giftQuotaService.addQuota(allocId, addQty, operator, remark);
        Result<Void> result = Result.success();
        result.setMessage("Quota added: " + addQty);
        return result;
    }

    @Operation(summary = "停用配额")
    @PutMapping("/{allocId}/disable")
    public Result<Void> disable(
            @PathVariable Long allocId,
            @RequestParam(defaultValue = "system") String operator) {
        giftQuotaService.disableAlloc(allocId, operator);
        Result<Void> result = Result.success();
        result.setMessage("Disabled");
        return result;
    }

    // ── 礼盒BOM拆解 ───────────────────────────────────────────────

    @Operation(summary = "预检礼盒赠品配额是否充足（不扣减）")
    @GetMapping("/bundle/check")
    public Result<BundleDeductionVO> checkBundle(
            @RequestParam Long bundleProductId,
            @RequestParam int saleQty,
            @RequestParam String channelTag) {
        return Result.success("ok",
                giftQuotaService.checkBundleGiftQuota(bundleProductId, saleQty, channelTag));
    }

    @Operation(summary = "礼盒出库-执行BOM拆解与赠品配额扣减")
    @PostMapping("/bundle/deduct")
    public Result<BundleDeductionVO> bundleDeduct(@RequestBody Map<String, Object> req) {
        Long bundleProductId = Long.valueOf(req.get("bundleProductId").toString());
        int saleQty = Integer.parseInt(req.get("saleQty").toString());
        String channelTag = req.getOrDefault("channelTag", "CAMPAIGN").toString();
        String orderNo = req.getOrDefault("orderNo", "").toString();
        String outboundNo = req.getOrDefault("outboundNo", "").toString();
        String operator = req.getOrDefault("operator", "system").toString();
        return Result.success("Deducted successfully",
                giftQuotaService.executeBundleDeduction(
                        bundleProductId, saleQty, channelTag, orderNo, outboundNo, operator));
    }

    // ── 单品赠品配额操作 ──────────────────────────────────────────

    @Operation(summary = "预占赠品配额（下单时调用）")
    @PostMapping("/reserve")
    public Result<Void> reserve(@RequestBody Map<String, Object> req) {
        Long productId = Long.valueOf(req.get("productId").toString());
        String channelTag = req.get("channelTag").toString();
        int qty = Integer.parseInt(req.get("qty").toString());
        String orderNo = req.getOrDefault("orderNo", "").toString();
        String operator = req.getOrDefault("operator", "system").toString();
        giftQuotaService.reserveGiftQuota(productId, channelTag, qty, orderNo, operator);
        Result<Void> result = Result.success();
        result.setMessage("Reserved " + qty + " units for order: " + orderNo);
        return result;
    }

    @Operation(summary = "确认扣减（出库时调用，同时释放预占）")
    @PostMapping("/confirm-deduct")
    public Result<Void> confirmDeduct(@RequestBody Map<String, Object> req) {
        Long productId = Long.valueOf(req.get("productId").toString());
        String channelTag = req.get("channelTag").toString();
        int qty = Integer.parseInt(req.get("qty").toString());
        String orderNo = req.getOrDefault("orderNo", "").toString();
        String outboundNo = req.getOrDefault("outboundNo", "").toString();
        String operator = req.getOrDefault("operator", "system").toString();
        giftQuotaService.confirmDeduction(productId, channelTag, qty, orderNo, outboundNo, operator);
        Result<Void> result = Result.success();
        result.setMessage("Deduction confirmed");
        return result;
    }

    @Operation(summary = "释放预占（取消订单时调用）")
    @PostMapping("/release")
    public Result<Void> release(@RequestBody Map<String, Object> req) {
        Long productId = Long.valueOf(req.get("productId").toString());
        String channelTag = req.get("channelTag").toString();
        int qty = Integer.parseInt(req.get("qty").toString());
        String orderNo = req.getOrDefault("orderNo", "").toString();
        String operator = req.getOrDefault("operator", "system").toString();
        giftQuotaService.releaseReservation(productId, channelTag, qty, orderNo, operator);
        Result<Void> result = Result.success();
        result.setMessage("Released " + qty + " units for order: " + orderNo);
        return result;
    }

    // ── 流水查询 ──────────────────────────────────────────────────

    @Operation(summary = "查询配额扣减流水")
    @GetMapping("/{allocId}/logs")
    public Result<List<GiftDeductionLog>> logs(
            @PathVariable Long allocId,
            @RequestParam(defaultValue = "20") int limit) {
        return Result.success("ok", giftQuotaService.getDeductionLogs(allocId, limit));
    }

    @Operation(summary = "配额扣减汇总统计")
    @GetMapping("/{allocId}/summary")
    public Result<List<Map<String, Object>>> summary(@PathVariable Long allocId) {
        return Result.success("ok", giftQuotaService.getDeductionSummary(allocId));
    }
}
