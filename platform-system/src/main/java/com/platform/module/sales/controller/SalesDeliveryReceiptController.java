package com.platform.module.sales.controller;

import com.platform.common.result.Result;
import com.platform.module.sales.dto.ReceiptDTO;
import com.platform.module.sales.entity.SalesDeliveryReceipt;
import com.platform.module.sales.service.SalesDeliveryReceiptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 销售发货签收Controller
 *
 * @author Platform
 * @date 2026-01-26
 */
@Slf4j
@RestController
@RequestMapping("/sales/receipt")
@RequiredArgsConstructor
@Tag(name = "销售发货签收管理", description = "签收确认、查询签收记录")
public class SalesDeliveryReceiptController {

    private final SalesDeliveryReceiptService receiptService;

    @PostMapping("/confirm")
    @Operation(summary = "确认签收", description = "客户确认签收或拒收")
    public Result<Boolean> confirmReceipt(@Validated @RequestBody ReceiptDTO receiptDTO) {
        log.info("确认签收，发货单ID: {}", receiptDTO.getDeliveryId());
        boolean success = receiptService.confirmReceipt(receiptDTO);
        return Result.success(success);
    }

    @GetMapping("/detail/{deliveryId}")
    @Operation(summary = "查询签收记录", description = "根据发货单ID查询签收记录")
    public Result<SalesDeliveryReceipt> getReceiptDetail(@PathVariable Long deliveryId) {
        log.info("查询签收记录，发货单ID: {}", deliveryId);
        SalesDeliveryReceipt receipt = receiptService.getByDeliveryId(deliveryId);
        return Result.success(receipt);
    }
}
