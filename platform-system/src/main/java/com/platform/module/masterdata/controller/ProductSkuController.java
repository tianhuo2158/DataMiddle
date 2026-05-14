package com.platform.module.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.entity.ProductSku;
import com.platform.module.masterdata.service.ProductSkuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品SKU管理控制器
 */
@Tag(name = "商品SKU规格管理")
@RestController
@RequestMapping("/masterdata/sku")
@RequiredArgsConstructor
public class ProductSkuController {

    private final ProductSkuService skuService;

    @Operation(summary = "分页查询SKU列表")
    @GetMapping("/page")
    public Result<IPage<ProductSku>> pageList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "商品ID") @RequestParam(required = false) Long productId,
            @Parameter(description = "SKU名称") @RequestParam(required = false) String skuName,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<ProductSku> page = new Page<>(current, size);
        return Result.success(skuService.pageList(page, productId, skuName, status));
    }

    @Operation(summary = "根据商品ID查询所有SKU")
    @GetMapping("/list/{productId}")
    public Result<List<ProductSku>> listByProductId(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        return Result.success(skuService.listByProductId(productId));
    }

    @Operation(summary = "根据ID查询SKU详情")
    @GetMapping("/{id}")
    public Result<ProductSku> getById(@Parameter(description = "SKU ID") @PathVariable Long id) {
        return Result.success(skuService.getById(id));
    }

    @Operation(summary = "创建SKU")
    @PostMapping
    public Result<Long> create(@RequestBody ProductSku sku) {
        Long id = skuService.createSku(sku);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "批量创建SKU")
    @PostMapping("/batch/{productId}")
    public Result<Boolean> batchCreate(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @RequestBody List<ProductSku> skus) {
        boolean success = skuService.batchCreateSkus(productId, skus);
        return success ? Result.success("批量创建成功", true) : Result.fail("批量创建失败");
    }

    @Operation(summary = "更新SKU")
    @PutMapping
    public Result<Boolean> update(@RequestBody ProductSku sku) {
        boolean success = skuService.updateSku(sku);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除SKU")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "SKU ID") @PathVariable Long id) {
        boolean success = skuService.deleteSku(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }
}
