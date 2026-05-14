package com.platform.module.production.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.production.dto.MaterialPickingRequest;
import com.platform.module.production.entity.MaterialPicking;
import com.platform.module.production.service.MaterialPickingService;
import com.platform.module.production.vo.MaterialPickingVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 生产领料控制器
 *
 * @author platform
 * @since 2026-01-09
 */
@Slf4j
@Tag(name = "生产领料管理", description = "生产领料相关接口")
@RestController
@RequestMapping("/production/picking")
@RequiredArgsConstructor
public class MaterialPickingController {

    private final MaterialPickingService pickingService;

    @Operation(summary = "创建领料单(基于工单)", description = "根据生产工单BOM自动生成领料单")
    @PostMapping("/create-by-order")
    public Result<String> createPickingByOrder(
            @Parameter(description = "工单ID") @RequestParam Long orderId,
            @Parameter(description = "仓库ID") @RequestParam Long warehouseId,
            @Parameter(description = "领料人") @RequestParam String picker) {
        try {
            String pickingNo = pickingService.createPickingByOrder(orderId, warehouseId, picker);
            return Result.success("领料单创建成功", pickingNo);
        } catch (Exception e) {
            log.error("创建领料单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "创建领料单(手动)", description = "手动指定领料物料和数量")
    @PostMapping("/create")
    public Result<String> createPicking(@RequestBody MaterialPickingRequest request) {
        try {
            String pickingNo = pickingService.createPicking(request);
            return Result.success("领料单创建成功", pickingNo);
        } catch (Exception e) {
            log.error("创建领料单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "审核领料单")
    @PostMapping("/audit")
    public Result<Boolean> auditPicking(
            @RequestParam String pickingNo,
            @RequestParam String auditor) {
        try {
            boolean success = pickingService.auditPicking(pickingNo, auditor);
            return Result.success("领料单审核成功", success);
        } catch (Exception e) {
            log.error("审核领料单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "执行出库")
    @PostMapping("/outbound")
    public Result<Boolean> executeOutbound(
            @RequestParam String pickingNo,
            @RequestParam String operator) {
        try {
            boolean success = pickingService.executeOutbound(pickingNo, operator);
            return Result.success("领料出库成功", success);
        } catch (Exception e) {
            log.error("执行出库失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "取消领料单")
    @PostMapping("/cancel")
    public Result<Boolean> cancelPicking(
            @RequestParam String pickingNo,
            @RequestParam String operator) {
        try {
            boolean success = pickingService.cancelPicking(pickingNo, operator);
            return Result.success("领料单取消成功", success);
        } catch (Exception e) {
            log.error("取消领料单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "查询领料单详情（含明细）")
    @GetMapping("/detail")
    public Result<MaterialPickingVO> getPickingDetail(@RequestParam String pickingNo) {
        try {
            MaterialPickingVO vo = pickingService.getPickingDetailFull(pickingNo);
            return Result.success(vo);
        } catch (Exception e) {
            log.error("查询领料单详情失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "分页查询领料单列表")
    @GetMapping("/page")
    public Result<Page<MaterialPickingVO>> listPicking(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status) {
        try {
            Page<MaterialPicking> page = new Page<>(current, size);
            Page<MaterialPickingVO> result = pickingService.listPickingVO(page, orderNo, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询领料单列表失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
