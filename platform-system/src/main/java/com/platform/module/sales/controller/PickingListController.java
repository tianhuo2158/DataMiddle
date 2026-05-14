package com.platform.module.sales.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.sales.service.PickingListService;
import com.platform.module.sales.vo.PickingListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 拣货单Controller
 *
 * @author platform
 * @since 2026-01-21
 */
@Slf4j
@RestController
@RequestMapping("/sales/picking")
@RequiredArgsConstructor
@Tag(name = "拣货单管理", description = "拣货单生成、查询、操作接口")
public class PickingListController {

    private final PickingListService pickingListService;

    @Operation(summary = "根据订单生成拣货单", description = "根据已审核的销售订单生成拣货单并预占库存")
    @PostMapping("/generate/{orderId}")
    public Result<Long> generateFromOrder(
            @Parameter(description = "销售订单ID", required = true)
            @PathVariable Long orderId) {
        log.info("生成拣货单请求 - 订单ID: {}", orderId);
        try {
            Long pickingId = pickingListService.generateFromOrder(orderId);
            return Result.success("拣货单生成成功", pickingId);
        } catch (Exception e) {
            log.error("生成拣货单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "批量生成拣货单", description = "批量为多个订单生成拣货单")
    @PostMapping("/batch-generate")
    public Result<Integer> batchGenerate(
            @Parameter(description = "订单ID数组", required = true)
            @RequestBody Long[] orderIds) {
        log.info("批量生成拣货单请求 - 订单数: {}", orderIds.length);
        try {
            Integer count = pickingListService.batchGenerate(orderIds);
            return Result.success("批量生成完成，成功数量: " + count, count);
        } catch (Exception e) {
            log.error("批量生成拣货单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "开始拣货", description = "开始拣货操作，状态从待拣货变为拣货中")
    @PostMapping("/start/{pickingId}")
    public Result<Void> startPicking(
            @Parameter(description = "拣货单ID", required = true)
            @PathVariable Long pickingId) {
        log.info("开始拣货请求 - 拣货单ID: {}", pickingId);
        try {
            pickingListService.startPicking(pickingId);
            return Result.success("拣货已开始", null);
        } catch (Exception e) {
            log.error("开始拣货失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "完成拣货", description = "完成拣货操作，状态变为已完成，订单进入待出库状态")
    @PostMapping("/complete/{pickingId}")
    public Result<Void> completePicking(
            @Parameter(description = "拣货单ID", required = true)
            @PathVariable Long pickingId) {
        log.info("完成拣货请求 - 拣货单ID: {}", pickingId);
        try {
            pickingListService.completePicking(pickingId);
            return Result.success("拣货已完成", null);
        } catch (Exception e) {
            log.error("完成拣货失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "取消拣货", description = "取消拣货操作，释放库存锁定")
    @PostMapping("/cancel/{pickingId}")
    public Result<Void> cancelPicking(
            @Parameter(description = "拣货单ID", required = true)
            @PathVariable Long pickingId,
            @Parameter(description = "取消原因")
            @RequestParam(required = false) String reason) {
        log.info("取消拣货请求 - 拣货单ID: {}, 原因: {}", pickingId, reason);
        try {
            pickingListService.cancelPicking(pickingId, reason);
            return Result.success("拣货已取消", null);
        } catch (Exception e) {
            log.error("取消拣货失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "查询拣货单详情", description = "根据ID查询拣货单详细信息，包含明细")
    @GetMapping("/{id}")
    public Result<PickingListVO> getById(
            @Parameter(description = "拣货单ID", required = true)
            @PathVariable Long id) {
        log.info("查询拣货单详情 - ID: {}", id);
        try {
            PickingListVO vo = pickingListService.getById(id);
            if (vo == null) {
                return Result.fail("拣货单不存在");
            }
            return Result.success(vo);
        } catch (Exception e) {
            log.error("查询拣货单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "分页查询拣货单", description = "分页查询拣货单列表，支持按状态、单号、订单筛选")
    @GetMapping("/page")
    public Result<Page<PickingListVO>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "状态：0-待拣货 1-拣货中 2-已完成 9-已取消") @RequestParam(required = false) Integer status,
            @Parameter(description = "拣货单号") @RequestParam(required = false) String pickingNo,
            @Parameter(description = "销售订单ID") @RequestParam(required = false) Long orderId) {
        log.info("分页查询拣货单 - current: {}, size: {}, status: {}", current, size, status);
        try {
            Page<PickingListVO> page = pickingListService.page(current, size, status, pickingNo, orderId);
            return Result.success(page);
        } catch (Exception e) {
            log.error("查询拣货单列表失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
