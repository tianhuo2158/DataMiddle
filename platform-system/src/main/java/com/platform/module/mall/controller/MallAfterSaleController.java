package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.dto.AfterSaleApplyRequest;
import com.platform.module.mall.dto.AfterSaleAuditRequest;
import com.platform.module.mall.service.MallAfterSaleService;
import com.platform.module.mall.vo.AfterSaleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 售后控制器
 *
 * @author platform
 * @since 2026-02-08
 */
@Slf4j
@RestController
@RequestMapping("/mall/after-sale")
@Tag(name = "售后管理", description = "售后相关接口")
public class MallAfterSaleController {

    @Autowired
    private MallAfterSaleService afterSaleService;

    @PostMapping("/apply")
    @Operation(summary = "申请售后")
    public Result<Long> applyAfterSale(@Valid @RequestBody AfterSaleApplyRequest request,
                                        @RequestParam @Parameter(description = "用户ID") Long userId) {
        Long afterSaleId = afterSaleService.applyAfterSale(request, userId);
        return Result.success("申请成功", afterSaleId);
    }

    @PostMapping("/audit")
    @Operation(summary = "审核售后")
    public Result<Void> auditAfterSale(@Valid @RequestBody AfterSaleAuditRequest request) {
        afterSaleService.auditAfterSale(request);
        Result<Void> result = Result.success();
        result.setMessage("审核成功");
        return result;
    }

    @PostMapping("/process/{afterSaleId}")
    @Operation(summary = "处理售后")
    public Result<Void> processAfterSale(@PathVariable @Parameter(description = "售后ID") Long afterSaleId) {
        afterSaleService.processAfterSale(afterSaleId);
        Result<Void> result = Result.success();
        result.setMessage("处理成功");
        return result;
    }

    @PostMapping("/complete/{afterSaleId}")
    @Operation(summary = "完成售后")
    public Result<Void> completeAfterSale(@PathVariable @Parameter(description = "售后ID") Long afterSaleId) {
        afterSaleService.completeAfterSale(afterSaleId);
        Result<Void> result = Result.success();
        result.setMessage("完成成功");
        return result;
    }

    @GetMapping("/detail/{afterSaleId}")
    @Operation(summary = "查询售后详情")
    public Result<AfterSaleVO> getAfterSaleDetail(@PathVariable @Parameter(description = "售后ID") Long afterSaleId,
                                                   @RequestParam @Parameter(description = "用户ID") Long userId) {
        AfterSaleVO afterSale = afterSaleService.getAfterSaleDetail(afterSaleId, userId);
        return Result.success("查询成功", afterSale);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询售后列表")
    public Result<IPage<AfterSaleVO>> getAfterSalePage(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页") Long current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页大小") Long size,
            @RequestParam(required = false) @Parameter(description = "服务类型") Integer serviceType,
            @RequestParam(required = false) @Parameter(description = "服务状态") Integer serviceStatus,
            @RequestParam @Parameter(description = "用户ID") Long userId) {
        Page<AfterSaleVO> page = new Page<>(current, size);
        IPage<AfterSaleVO> result = afterSaleService.getAfterSalePage(page, serviceType, serviceStatus, userId);
        return Result.success("查询成功", result);
    }

    @PutMapping("/cancel/{afterSaleId}")
    @Operation(summary = "取消售后申请")
    public Result<Void> cancelAfterSale(@PathVariable @Parameter(description = "售后ID") Long afterSaleId,
                                         @RequestParam @Parameter(description = "用户ID") Long userId) {
        afterSaleService.cancelAfterSale(afterSaleId, userId);
        Result<Void> result = Result.success();
        result.setMessage("取消成功");
        return result;
    }
}
