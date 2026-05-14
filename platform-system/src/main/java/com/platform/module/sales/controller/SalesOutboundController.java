package com.platform.module.sales.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.sales.entity.SalesOutboundOrder;
import com.platform.module.sales.service.SalesOutboundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 销售出库单Controller
 * 
 * @author AI Assistant
 * @date 2026-02-10
 */
@Slf4j
@RestController
@RequestMapping("/sales/outbound")
@Tag(name = "销售出库管理", description = "Sales Outbound Management")
public class SalesOutboundController {
    
    @Autowired
    private SalesOutboundService outboundService;
    
    /**
     * 1. 创建出库单
     * POST /sales/outbound/create
     */
    @PostMapping("/create")
    @Operation(summary = "创建出库单", description = "基于订单创建出库单")
    public Result<Long> create(@RequestBody Map<String, Object> params) {
        log.info("Create outbound order: {}", params);
        
        Long orderId = Long.valueOf(params.get("orderId").toString());
        Long id = outboundService.createOutbound(orderId);
        
        return Result.success("Create outbound order successfully", id);
    }
    
    /**
     * 2. 审核出库单
     * POST /sales/outbound/audit/{id}
     */
    @PostMapping("/audit/{id}")
    @Operation(summary = "审核出库单", description = "审核通过或拒绝")
    public Result<Void> audit(
        @PathVariable Long id,
        @RequestBody Map<String, Object> params
    ) {
        log.info("Audit outbound order: id={}, params={}", id, params);
        
        Boolean approved = (Boolean) params.get("approved");
        String auditUser = (String) params.get("auditUser");
        
        outboundService.auditOutbound(id, approved, auditUser);
        
        Result<Void> result = Result.success();
        result.setMessage("Audit completed");
        return result;
    }
    
    /**
     * 3. 确认出库
     * POST /sales/outbound/confirm/{id}
     */
    @PostMapping("/confirm/{id}")
    @Operation(summary = "确认出库", description = "确认出库并扣减库存")
    public Result<Void> confirm(
        @PathVariable Long id,
        @RequestBody Map<String, Object> params
    ) {
        log.info("Confirm outbound: id={}, params={}", id, params);
        
        String outboundUser = (String) params.get("outboundUser");
        outboundService.confirmOutbound(id, outboundUser);
        
        Result<Void> result = Result.success();
        result.setMessage("Outbound confirmed");
        return result;
    }
    
    /**
     * 4. 取消出库单
     * POST /sales/outbound/cancel/{id}
     */
    @PostMapping("/cancel/{id}")
    @Operation(summary = "取消出库单", description = "取消出库单")
    public Result<Void> cancel(@PathVariable Long id) {
        log.info("Cancel outbound order: {}", id);
        
        outboundService.cancelOutbound(id);
        
        Result<Void> result = Result.success();
        result.setMessage("Outbound cancelled");
        return result;
    }
    
    /**
     * 5. 出库单详情（含明细）
     * GET /sales/outbound/detail/{id}
     */
    @GetMapping("/detail/{id}")
    @Operation(summary = "出库单详情", description = "查询出库单详情（含明细）")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        log.info("Get outbound detail: {}", id);
        
        Map<String, Object> detail = outboundService.getDetailById(id);
        return Result.success("Query successful", detail);
    }
    
    /**
     * 6. 出库单分页列表
     * GET /sales/outbound/page?current=1&size=10&status=PENDING
     */
    @GetMapping("/page")
    @Operation(summary = "出库单分页列表", description = "分页查询出库单列表")
    public Result<IPage<SalesOutboundOrder>> page(
        @RequestParam(defaultValue = "1") Integer current,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) String status
    ) {
        log.info("Page outbound orders: current={}, size={}, status={}", current, size, status);
        
        Page<SalesOutboundOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<SalesOutboundOrder> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null && !status.isEmpty()) {
            wrapper.eq(SalesOutboundOrder::getStatus, status);
        }
        
        wrapper.orderByDesc(SalesOutboundOrder::getCreateTime);
        IPage<SalesOutboundOrder> result = outboundService.page(page, wrapper);
        
        return Result.success("Query successful", result);
    }
    
    /**
     * 7. 根据订单查询出库单
     * GET /sales/outbound/by-order/{orderId}
     */
    @GetMapping("/by-order/{orderId}")
    @Operation(summary = "根据订单查询出库单", description = "查询指定订单的所有出库单")
    public Result<List<SalesOutboundOrder>> getByOrderId(@PathVariable Long orderId) {
        log.info("Get outbound by orderId: {}", orderId);
        
        List<SalesOutboundOrder> list = outboundService.getByOrderId(orderId);
        return Result.success("Query successful", list);
    }
    
    /**
     * 8. 出库统计
     * GET /sales/outbound/statistics
     */
    @GetMapping("/statistics")
    @Operation(summary = "出库统计", description = "按状态统计出库单数量")
    public Result<Map<String, Long>> getStatistics() {
        log.info("Get outbound statistics");
        
        Map<String, Long> stats = outboundService.getStatistics();
        return Result.success("Query successful", stats);
    }
}
