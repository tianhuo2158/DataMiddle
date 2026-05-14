package com.platform.module.oms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.service.IOmsOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * OMS订单管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/oms/order")
@RequiredArgsConstructor
@Tag(name = "OMS订单管理", description = "订单聚合、路由、推送管理")
public class OmsOrderController {
    
    private final IOmsOrderService omsOrderService;
    
    /**
     * 分页查询OMS订单
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询OMS订单")
    public Result<Page<OmsOrder>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "平台类型") @RequestParam(required = false) String platformType,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer orderStatus
    ) {
        Page<OmsOrder> page = new Page<>(pageNum, pageSize);
        Page<OmsOrder> result = omsOrderService.pageQuery(page, platformType, orderStatus);
        return Result.success(result);
    }
    
    /**
     * 根据OMS订单号查询
     */
    @GetMapping("/oms-no/{omsOrderNo}")
    @Operation(summary = "根据OMS订单号查询")
    public Result<OmsOrder> getByOmsOrderNo(
            @Parameter(description = "OMS订单号") @PathVariable String omsOrderNo
    ) {
        OmsOrder order = omsOrderService.getByOmsOrderNo(omsOrderNo);
        return Result.success(order);
    }
    
    /**
     * 根据平台订单号查询
     */
    @GetMapping("/platform-no/{platformOrderNo}")
    @Operation(summary = "根据平台订单号查询")
    public Result<OmsOrder> getByPlatformOrderNo(
            @Parameter(description = "平台订单号") @PathVariable String platformOrderNo,
            @Parameter(description = "平台类型") @RequestParam String platformType
    ) {
        OmsOrder order = omsOrderService.getByPlatformOrderNo(platformOrderNo, platformType);
        return Result.success(order);
    }
    
    /**
     * 创建OMS订单
     */
    @PostMapping
    @Operation(summary = "创建OMS订单")
    public Result<Long> create(@RequestBody OmsOrder order) {
        Long orderId = omsOrderService.createOrder(order);
        return Result.success("创建OMS订单成功", orderId);
    }
    
    /**
     * 更新订单状态
     */
    @PutMapping("/{orderId}/status")
    @Operation(summary = "更新订单状态")
    public Result<Void> updateStatus(
            @Parameter(description = "订单ID") @PathVariable Long orderId,
            @Parameter(description = "订单状态") @RequestParam Integer orderStatus
    ) {
        boolean success = omsOrderService.updateOrderStatus(orderId, orderStatus);
        return success ? Result.success() : Result.error("更新订单状态失败");
    }
    
    /**
     * 查询待路由订单
     */
    @GetMapping("/pending-routing")
    @Operation(summary = "查询待路由订单", description = "查询状态为待路由(1)的订单")
    public Result<java.util.List<OmsOrder>> getPendingRoutingOrders() {
        // 查询状态为1(待路由)的订单
        java.util.List<OmsOrder> orders = omsOrderService.lambdaQuery()
                .eq(OmsOrder::getOrderStatus, 1)
                .orderByDesc(OmsOrder::getCreateTime)
                .list();
        return Result.success(orders);
    }
    
    /**
     * 根据订单ID查询
     */
    @GetMapping("/{orderId}")
    @Operation(summary = "根据订单ID查询")
    public Result<OmsOrder> getById(
            @Parameter(description = "订单ID") @PathVariable Long orderId
    ) {
        OmsOrder order = omsOrderService.getById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }
}
