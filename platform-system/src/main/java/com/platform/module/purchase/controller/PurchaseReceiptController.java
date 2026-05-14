package com.platform.module.purchase.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.purchase.entity.PurchaseReceipt;
import com.platform.module.purchase.service.PurchaseReceiptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 采购收货单Controller
 */
@Tag(name = "采购收货单管理")
@RestController
@RequestMapping("/purchase/receipt")
@RequiredArgsConstructor
public class PurchaseReceiptController {

    private final PurchaseReceiptService purchaseReceiptService;

    @Operation(summary = "分页查询收货单")
    @GetMapping("/list")
    public Result<Page<PurchaseReceipt>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            PurchaseReceipt query) {
        Page<PurchaseReceipt> pageParam = new Page<>(page, pageSize);
        Page<PurchaseReceipt> result = purchaseReceiptService.pageReceipts(pageParam, query);
        return Result.success(result);
    }

    @Operation(summary = "查询收货单详情")
    @GetMapping("/detail/{id}")
    public Result<PurchaseReceipt> detail(@PathVariable Long id) {
        PurchaseReceipt receipt = purchaseReceiptService.getReceiptWithItems(id);
        return Result.success(receipt);
    }

    @Operation(summary = "创建收货单（基于采购订单）")
    @PostMapping("/create")
    public Result<PurchaseReceipt> create(@RequestParam Long orderId) {
        PurchaseReceipt receipt = purchaseReceiptService.createReceipt(orderId);
        return Result.success(receipt);
    }

    @Operation(summary = "收货登记")
    @PostMapping("/receive")
    public Result<Boolean> receive(
            @RequestParam Long receiptId,
            @RequestBody List<Long> itemIds) {
        Boolean success = purchaseReceiptService.receiveGoods(receiptId, itemIds);
        return Result.success(success);
    }

    @Operation(summary = "提交质检")
    @PostMapping("/submit-qc")
    public Result<Boolean> submitQualityCheck(@RequestParam Long receiptId) {
        Boolean success = purchaseReceiptService.submitQualityCheck(receiptId);
        return Result.success(success);
    }

    @Operation(summary = "生成入库单")
    @PostMapping("/generate-inbound")
    public Result<Long> generateInbound(@RequestParam Long receiptId) {
        Long inboundId = purchaseReceiptService.generateInbound(receiptId);
        return Result.success(inboundId);
    }

    @Operation(summary = "取消收货单")
    @PostMapping("/cancel")
    public Result<Boolean> cancel(
            @RequestParam Long receiptId,
            @RequestParam String reason) {
        Boolean success = purchaseReceiptService.cancelReceipt(receiptId, reason);
        return Result.success(success);
    }

    @Operation(summary = "根据订单ID查询收货单列表")
    @GetMapping("/list-by-order/{orderId}")
    public Result<List<PurchaseReceipt>> listByOrder(@PathVariable Long orderId) {
        List<PurchaseReceipt> receipts = purchaseReceiptService.listByOrderId(orderId);
        return Result.success(receipts);
    }

    @Operation(summary = "收货进度统计")
    @GetMapping("/statistics/{orderId}")
    public Result<Object> statistics(@PathVariable Long orderId) {
        Object stats = purchaseReceiptService.getReceiptStatistics(orderId);
        return Result.success(stats);
    }
}
