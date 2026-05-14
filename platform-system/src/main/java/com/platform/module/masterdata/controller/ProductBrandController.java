package com.platform.module.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.entity.ProductBrand;
import com.platform.module.masterdata.service.ProductBrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 品牌管理控制器
 */
@Tag(name = "品牌管理")
@RestController
@RequestMapping("/masterdata/brand")
@RequiredArgsConstructor
public class ProductBrandController {

    private final ProductBrandService brandService;

    @Operation(summary = "分页查询品牌列表")
    @GetMapping("/page")
    public Result<IPage<ProductBrand>> pageList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "品牌名称") @RequestParam(required = false) String brandName,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<ProductBrand> page = new Page<>(current, size);
        return Result.success(brandService.pageList(page, brandName, status));
    }

    @Operation(summary = "查询所有启用品牌（下拉框）")
    @GetMapping("/list")
    public Result<List<ProductBrand>> listEnabled() {
        return Result.success(brandService.listEnabled());
    }

    @Operation(summary = "根据ID查询品牌详情")
    @GetMapping("/{id}")
    public Result<ProductBrand> getById(@Parameter(description = "品牌ID") @PathVariable Long id) {
        return Result.success(brandService.getById(id));
    }

    @Operation(summary = "创建品牌")
    @PostMapping
    public Result<Long> create(@RequestBody ProductBrand brand) {
        Long id = brandService.createBrand(brand);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "更新品牌")
    @PutMapping
    public Result<Boolean> update(@RequestBody ProductBrand brand) {
        boolean success = brandService.updateBrand(brand);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除品牌")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "品牌ID") @PathVariable Long id) {
        boolean success = brandService.deleteBrand(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }

    @Operation(summary = "批量启用/禁用品牌")
    @PutMapping("/batch/status")
    public Result<Boolean> batchUpdateStatus(
            @RequestBody List<Long> ids,
            @Parameter(description = "状态 0-禁用 1-启用") @RequestParam Integer status) {
        boolean success = brandService.batchUpdateStatus(ids, status);
        return success ? Result.success("操作成功", true) : Result.fail("操作失败");
    }
}
