package com.platform.module.tms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.tms.entity.TmsDeliveryOrder;
import com.platform.module.tms.entity.TmsTrace;
import com.platform.module.tms.service.ITmsDeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * TMS配送订单Controller
 */
@Slf4j
@RestController
@RequestMapping("/tms/delivery")
@RequiredArgsConstructor
@Tag(name = "TMS配送管理", description = "配送单管理、轨迹查询、状态更新")
public class TmsDeliveryController {

    private final ITmsDeliveryService tmsDeliveryService;

    /** 分页查询配送订单 */
    @GetMapping("/page")
    @Operation(summary = "分页查询配送订单")
    public Result<Page<TmsDeliveryOrder>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String omsOrderNo,
            @RequestParam(required = false) String waybillNo,
            @RequestParam(required = false) String carrierCode,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String sourcePlatform
    ) {
        Page<TmsDeliveryOrder> page = new Page<>(pageNum, pageSize);
        Page<TmsDeliveryOrder> result = tmsDeliveryService.pageQuery(
                page, omsOrderNo, waybillNo, carrierCode, status, sourcePlatform);
        return Result.success(result);
    }

    /** 根据ID查询配送订单详情 */
    @GetMapping("/{id}")
    @Operation(summary = "查询配送订单详情")
    public Result<TmsDeliveryOrder> getById(
            @Parameter(description = "配送单ID") @PathVariable Long id
    ) {
        TmsDeliveryOrder order = tmsDeliveryService.getById(id);
        return Result.success(order);
    }

    /** 根据运单号查询 */
    @GetMapping("/waybill/{waybillNo}")
    @Operation(summary = "根据运单号查询配送单")
    public Result<TmsDeliveryOrder> getByWaybillNo(
            @Parameter(description = "运单号") @PathVariable String waybillNo
    ) {
        TmsDeliveryOrder order = tmsDeliveryService.getByWaybillNo(waybillNo);
        return Result.success(order);
    }

    /** 创建配送订单 */
    @PostMapping
    @Operation(summary = "创建配送订单")
    public Result<Long> create(@RequestBody TmsDeliveryOrder order) {
        try {
            Long id = tmsDeliveryService.createDeliveryOrder(order);
            return Result.success("配送订单创建成功", id);
        } catch (Exception e) {
            log.error("Create TMS delivery order failed", e);
            return Result.fail("创建失败：" + e.getMessage());
        }
    }

    /** 更新配送状态 */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新配送状态")
    public Result<Void> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "状态: 0待揽收 1已揽收 2运输中 3派送中 4已签收 5异常 6已取消")
            @RequestParam Integer status,
            @RequestParam(required = false) String remark
    ) {
        try {
            tmsDeliveryService.updateStatus(id, status, remark);
            Result<Void> result = Result.success();
            result.setMessage("状态更新成功");
            return result;
        } catch (Exception e) {
            log.error("Update TMS delivery status failed", e);
            return Result.fail("更新失败：" + e.getMessage());
        }
    }

    /** 查询轨迹 */
    @GetMapping("/{id}/traces")
    @Operation(summary = "查询配送轨迹")
    public Result<List<TmsTrace>> getTraces(
            @PathVariable Long id
    ) {
        List<TmsTrace> traces = tmsDeliveryService.getTraces(id);
        return Result.success(traces);
    }

    /** 手动添加轨迹 */
    @PostMapping("/{id}/trace")
    @Operation(summary = "手动添加轨迹节点")
    public Result<Void> addTrace(
            @PathVariable Long id,
            @RequestBody TmsTrace trace
    ) {
        try {
            trace.setDeliveryOrderId(id);
            tmsDeliveryService.addTrace(trace);
            Result<Void> result = Result.success();
            result.setMessage("轨迹添加成功");
            return result;
        } catch (Exception e) {
            log.error("Add TMS trace failed", e);
            return Result.fail("添加失败：" + e.getMessage());
        }
    }

    /** 同步物流轨迹 */
    @PostMapping("/{id}/sync-trace")
    @Operation(summary = "同步物流轨迹（对接第三方查询API）")
    public Result<Map<String, Object>> syncTrace(
            @PathVariable Long id
    ) {
        try {
            Map<String, Object> result = tmsDeliveryService.syncTrace(id);
            return Result.success("轨迹同步成功", result);
        } catch (Exception e) {
            log.error("Sync TMS trace failed", e);
            return Result.fail("同步失败：" + e.getMessage());
        }
    }

    /** 统计数据 */
    @GetMapping("/statistics")
    @Operation(summary = "配送统计数据")
    public Result<Map<String, Object>> statistics() {
        try {
            Map<String, Object> stats = tmsDeliveryService.getStatistics();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("Get TMS statistics failed", e);
            return Result.fail("获取统计失败：" + e.getMessage());
        }
    }

    /** 从OMS批量创建配送单 */
    @PostMapping("/batch-create-from-oms")
    @Operation(summary = "从OMS订单批量创建配送单")
    public Result<Map<String, Object>> batchCreateFromOms(
            @RequestBody List<String> omsOrderNos
    ) {
        try {
            int created = tmsDeliveryService.batchCreateFromOms(omsOrderNos);
            return Result.success("批量创建完成", Map.of(
                    "total", omsOrderNos.size(),
                    "created", created
            ));
        } catch (Exception e) {
            log.error("Batch create TMS delivery failed", e);
            return Result.fail("批量创建失败：" + e.getMessage());
        }
    }
}
