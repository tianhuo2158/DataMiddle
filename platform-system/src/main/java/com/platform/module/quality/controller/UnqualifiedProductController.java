package com.platform.module.quality.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.quality.entity.UnqualifiedProduct;
import com.platform.module.quality.service.IUnqualifiedProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 不合格品处理Controller
 */
@Tag(name = "不合格品处理", description = "不合格品记录、处理等功能")
@RestController
@RequestMapping("/quality/unqualified")
@RequiredArgsConstructor
public class UnqualifiedProductController {

    private final IUnqualifiedProductService unqualifiedProductService;

    /**
     * 创建不合格品记录
     */
    @PostMapping("/create")
    @Operation(summary = "创建不合格品记录")
    public Result<UnqualifiedProduct> create(@RequestBody UnqualifiedProduct unqualifiedProduct) {
        UnqualifiedProduct result = unqualifiedProductService.createUnqualifiedProduct(unqualifiedProduct);
        return Result.success(result);
    }

    /**
     * 处理不合格品
     */
    @PostMapping("/handle/{unqualifiedId}")
    @Operation(summary = "处理不合格品", description = "返工/报废/让步接收/退货")
    public Result<Void> handle(
            @Parameter(description = "不合格品ID") @PathVariable Long unqualifiedId,
            @Parameter(description = "处理方式:1返工,2报废,3让步接收,4退货") @RequestParam Integer handlingMethod,
            @Parameter(description = "处理人ID") @RequestParam Long handlerId,
            @Parameter(description = "处理人姓名") @RequestParam String handlerName,
            @Parameter(description = "处理结果") @RequestParam String handlingResult
    ) {
        unqualifiedProductService.handleUnqualifiedProduct(
                unqualifiedId, handlingMethod, handlerId, handlerName, handlingResult);
        return Result.success();
    }

    /**
     * 分页查询不合格品
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询不合格品")
    public Result<IPage<UnqualifiedProduct>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "处理状态") @RequestParam(required = false) Integer handlingStatus,
            @Parameter(description = "商品ID") @RequestParam(required = false) Long productId
    ) {
        Page<UnqualifiedProduct> page = new Page<>(pageNum, pageSize);
        IPage<UnqualifiedProduct> result = unqualifiedProductService.lambdaQuery()
                .eq(handlingStatus != null, UnqualifiedProduct::getHandlingStatus, handlingStatus)
                .eq(productId != null, UnqualifiedProduct::getProductId, productId)
                .orderByDesc(UnqualifiedProduct::getCreateTime)
                .page(page);
        return Result.success(result);
    }

    /**
     * 查询不合格品详情
     */
    @GetMapping("/{unqualifiedId}")
    @Operation(summary = "查询不合格品详情")
    public Result<UnqualifiedProduct> getById(
            @Parameter(description = "不合格品ID") @PathVariable Long unqualifiedId
    ) {
        UnqualifiedProduct unqualifiedProduct = unqualifiedProductService.getById(unqualifiedId);
        if (unqualifiedProduct == null) {
            return Result.error("不合格品记录不存在");
        }
        return Result.success(unqualifiedProduct);
    }
}
