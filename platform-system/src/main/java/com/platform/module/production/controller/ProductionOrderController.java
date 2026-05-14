package com.platform.module.production.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.production.dto.ProductionOrderRequest;
import com.platform.module.production.entity.ProductionOrder;
import com.platform.module.production.service.ProductionOrderService;
import com.platform.module.production.vo.ProductionOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 生产工单控制器
 *
 * @author platform
 * @since 2026-01-08
 */
@Slf4j
@RestController
@RequestMapping("/production/order")
@Tag(name = "生产工单管理")
public class ProductionOrderController {

    @Autowired
    private ProductionOrderService orderService;

    @PostMapping("/create")
    @Operation(summary = "创建生产工单")
    public Result<String> createOrder(@RequestBody ProductionOrderRequest request) {
        try {
            String orderNo = orderService.createOrder(request);
            return Result.success(orderNo);
        } catch (Exception e) {
            log.error("创建生产工单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/audit")
    @Operation(summary = "审核生产工单")
    public Result<Void> auditOrder(@RequestParam String orderNo,
                                    @RequestParam String auditPerson,
                                    @RequestParam boolean pass,
                                    @RequestParam(required = false) String reason) {
        try {
            orderService.auditOrder(orderNo, auditPerson, pass, reason);
            return Result.success();
        } catch (Exception e) {
            log.error("审核生产工单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/start")
    @Operation(summary = "开始生产")
    public Result<Void> startProduction(@RequestParam String orderNo,
                                         @RequestParam String startPerson) {
        try {
            orderService.startProduction(orderNo, startPerson);
            return Result.success();
        } catch (Exception e) {
            log.error("开始生产失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/finish")
    @Operation(summary = "完成生产")
    public Result<Void> finishProduction(@RequestParam String orderNo,
                                          @RequestParam String finishPerson) {
        try {
            orderService.finishProduction(orderNo, finishPerson);
            return Result.success();
        } catch (Exception e) {
            log.error("完成生产失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消工单")
    public Result<Void> cancelOrder(@RequestParam String orderNo,
                                     @RequestParam String reason) {
        try {
            orderService.cancelOrder(orderNo, reason);
            return Result.success();
        } catch (Exception e) {
            log.error("取消工单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/detail")
    @Operation(summary = "查询工单详情（简单）")
    public Result<?> getDetail(@RequestParam String orderNo) {
        try {
            return Result.success(orderService.getByOrderNo(orderNo));
        } catch (Exception e) {
            log.error("查询工单详情失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/detail-full")
    @Operation(summary = "查询工单完整详情（含物料明细）")
    public Result<ProductionOrderVO> getDetailFull(@RequestParam String orderNo) {
        try {
            ProductionOrderVO vo = orderService.getDetailByOrderNo(orderNo);
            return Result.success(vo);
        } catch (Exception e) {
            log.error("查询工单完整详情失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询工单列表")
    public Result<IPage<ProductionOrderVO>> pageOrders(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String keyword) {
        try {
            Page<ProductionOrder> page = new Page<>(current, size);
            IPage<ProductionOrderVO> result = orderService.pageOrders(page, status, warehouseId, keyword);
            return Result.success(result);
        } catch (Exception e) {
            log.error("分页查询工单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/list")
    @Operation(summary = "查询工单列表（不分页）")
    public Result<?> getList(@RequestParam(required = false) Integer status,
                              @RequestParam(required = false) Long warehouseId) {
        try {
            return Result.success(orderService.getOrderList(status, warehouseId));
        } catch (Exception e) {
            log.error("查询工单列表失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
