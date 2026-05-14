package com.platform.module.integration.controller;

import com.platform.common.result.Result;
import com.platform.module.integration.dto.wdt.WdtSalesOrderDTO;
import com.platform.module.integration.service.WdtIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 旺店通集成接口
 */
@RestController
@RequestMapping("/integration/wdt")
@RequiredArgsConstructor
@Tag(name = "旺店通集成", description = "旺店通系统集成接口")
public class WdtIntegrationController {

    private final WdtIntegrationService wdtIntegrationService;

    @PostMapping("/products/{productId}/sync")
    @Operation(summary = "同步商品到旺店通", description = "将指定商品同步到旺店通系统")
    public Result<Void> syncProduct(@PathVariable Long productId) {
        wdtIntegrationService.syncProduct(productId);
        return Result.success();
    }

    @PostMapping("/products/batch-sync")
    @Operation(summary = "批量同步商品", description = "批量同步所有启用的商品到旺店通")
    public Result<Void> batchSyncProducts() {
        wdtIntegrationService.batchSyncProducts();
        return Result.success();
    }

    @PostMapping("/sales/receive")
    @Operation(summary = "接收销售订单", description = "接收旺店通门店销售订单")
    public Result<Void> receiveSalesOrder(@RequestBody WdtSalesOrderDTO orderDTO) {
        wdtIntegrationService.receiveSalesOrder(orderDTO);
        return Result.success();
    }
}
