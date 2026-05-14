package com.platform.module.distributor.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.distributor.dto.DistOrderSubmitDTO;
import com.platform.module.distributor.entity.DistOrder;
import com.platform.module.distributor.entity.DistOrderDetail;
import com.platform.module.distributor.service.IDistOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 分销订单Controller
 */
@Slf4j
@RestController
@RequestMapping("/distributor/order")
@RequiredArgsConstructor
@Tag(name = "B端分销系统-分销订单", description = "分销订单提交、审核、查询")
public class DistOrderController {

    private final IDistOrderService orderService;

    @Operation(summary = "分页查询分销订单")
    @GetMapping("/page")
    public Result<IPage<DistOrder>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "分销商ID") @RequestParam(required = false) Long distributorId,
            @Parameter(description = "订单状态:1-待审核 2-已审核 3-已发货 4-已完成 5-已取消") @RequestParam(required = false) Integer orderStatus,
            @Parameter(description = "付款状态:1-未付款 2-部分付款 3-已付款") @RequestParam(required = false) Integer paymentStatus,
            @Parameter(description = "开始日期 yyyy-MM-dd") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期 yyyy-MM-dd") @RequestParam(required = false) String endDate) {
        return Result.success("查询成功",
                orderService.page(pageNum, pageSize, distributorId, orderStatus, paymentStatus, startDate, endDate));
    }

    @Operation(summary = "查询订单详情")
    @GetMapping("/{id}")
    public Result<DistOrder> getById(@PathVariable Long id) {
        return Result.success("查询成功", orderService.getById(id));
    }

    @Operation(summary = "查询订单明细")
    @GetMapping("/{id}/details")
    public Result<List<DistOrderDetail>> getDetails(@PathVariable Long id) {
        return Result.success("查询成功", orderService.getDetails(id));
    }

    @Operation(summary = "提交分销订单")
    @PostMapping("/submit")
    public Result<Void> submit(@RequestBody DistOrderSubmitDTO dto) {
        try {
            orderService.submit(dto.getOrder(), dto.getDetails());
            Result<Void> r = Result.success(); r.setMessage("订单提交成功"); return r;
        } catch (Exception e) {
            log.error("Submit dist order error: {}", e.getMessage(), e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "审核分销订单")
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            Integer auditStatus = (Integer) body.get("auditStatus"); // 2-通过 3-拒绝
            String auditReason = (String) body.get("auditReason");
            String auditBy = (String) body.getOrDefault("auditBy", "admin");
            orderService.audit(id, auditStatus, auditReason, auditBy);
            String msg = auditStatus == 2 ? "审核通过" : "审核拒绝";
            Result<Void> r = Result.success(); r.setMessage(msg); return r;
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "取消分销订单")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id,
                               @RequestBody Map<String, String> body) {
        try {
            orderService.cancel(id, body.get("reason"));
            Result<Void> r = Result.success(); r.setMessage("订单已取消"); return r;
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "订单统计（待审核/已审核/已发货数量）")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics(
            @RequestParam(required = false) Long distributorId) {
        return Result.success("查询成功", orderService.statistics(distributorId));
    }
}
