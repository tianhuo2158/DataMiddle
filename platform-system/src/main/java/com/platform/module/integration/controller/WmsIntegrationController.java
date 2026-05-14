package com.platform.module.integration.controller;

import com.platform.common.result.Result;
import com.platform.module.integration.dto.wms.WmsCallbackDTO;
import com.platform.module.integration.dto.wms.WmsInboundOrderDTO;
import com.platform.module.integration.dto.wms.WmsOutboundOrderDTO;
import com.platform.module.integration.service.WmsIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * WMS集成接口
 */
@RestController
@RequestMapping("/integration/wms")
@RequiredArgsConstructor
@Tag(name = "WMS集成", description = "WMS仓储系统集成接口")
public class WmsIntegrationController {

    private final WmsIntegrationService wmsIntegrationService;

    @PostMapping("/products/{productId}/sync")
    @Operation(summary = "同步商品到WMS", description = "将指定商品同步到WMS系统")
    public Result<Void> syncProduct(@PathVariable Long productId) {
        wmsIntegrationService.syncProduct(productId);
        return Result.success();
    }

    @PostMapping("/products/batch-sync")
    @Operation(summary = "批量同步商品", description = "批量同步所有启用的商品到WMS")
    public Result<Void> batchSyncProducts() {
        wmsIntegrationService.batchSyncProducts();
        return Result.success();
    }

    @PostMapping("/inbounds/create")
    @Operation(summary = "创建入库单", description = "创建入库单并推送到WMS")
    public Result<Void> createInboundOrder(@RequestBody WmsInboundOrderDTO orderDTO) {
        wmsIntegrationService.createInboundOrder(orderDTO);
        return Result.success();
    }

    @PostMapping("/outbounds/create")
    @Operation(summary = "创建出库单", description = "创建出库单并推送到WMS")
    public Result<Void> createOutboundOrder(@RequestBody WmsOutboundOrderDTO orderDTO) {
        wmsIntegrationService.createOutboundOrder(orderDTO);
        return Result.success();
    }

    @PostMapping("/inbounds/callback")
    @Operation(summary = "入库回调", description = "接收WMS入库完成回调")
    public Result<Void> receiveInboundCallback(@RequestBody WmsCallbackDTO callbackDTO) {
        wmsIntegrationService.receiveInboundCallback(callbackDTO);
        return Result.success();
    }

    @PostMapping("/outbounds/callback")
    @Operation(summary = "出库回调", description = "接收WMS出库完成回调")
    public Result<Void> receiveOutboundCallback(@RequestBody WmsCallbackDTO callbackDTO) {
        wmsIntegrationService.receiveOutboundCallback(callbackDTO);
        return Result.success();
    }

    @GetMapping("/stock/query")
    @Operation(summary = "查询WMS库存", description = "根据商品编码查询WMS库存数量")
    public Result<Integer> queryStock(@RequestParam String productCode) {
        Integer stock = wmsIntegrationService.queryStock(productCode);
        return Result.success(stock);
    }
}
