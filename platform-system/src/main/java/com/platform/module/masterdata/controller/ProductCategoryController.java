package com.platform.module.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.entity.ProductCategory;
import com.platform.module.masterdata.service.ProductCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类管理控制器
 */
@Tag(name = "商品分类管理")
@RestController
@RequestMapping("/masterdata/category")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final ProductCategoryService categoryService;

    @Operation(summary = "分页查询分类列表")
    @GetMapping("/page")
    public Result<IPage<ProductCategory>> pageList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "分类名称") @RequestParam(required = false) String categoryName,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "父分类ID") @RequestParam(required = false) Long parentId) {
        Page<ProductCategory> page = new Page<>(current, size);
        return Result.success(categoryService.pageList(page, categoryName, status, parentId));
    }

    @Operation(summary = "查询树形分类（所有启用分类）")
    @GetMapping("/tree")
    public Result<List<ProductCategory>> listTree() {
        return Result.success(categoryService.listTree());
    }

    @Operation(summary = "根据父ID查询子分类")
    @GetMapping("/children/{parentId}")
    public Result<List<ProductCategory>> listChildren(
            @Parameter(description = "父分类ID，0表示顶级") @PathVariable Long parentId) {
        return Result.success(categoryService.listByParentId(parentId));
    }

    @Operation(summary = "查询顶级分类")
    @GetMapping("/top")
    public Result<List<ProductCategory>> listTop() {
        return Result.success(categoryService.listByParentId(0L));
    }

    @Operation(summary = "根据ID查询分类详情")
    @GetMapping("/{id}")
    public Result<ProductCategory> getById(@Parameter(description = "分类ID") @PathVariable Long id) {
        return Result.success(categoryService.getById(id));
    }

    @Operation(summary = "创建分类")
    @PostMapping
    public Result<Long> create(@RequestBody ProductCategory category) {
        Long id = categoryService.createCategory(category);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "更新分类")
    @PutMapping
    public Result<Boolean> update(@RequestBody ProductCategory category) {
        boolean success = categoryService.updateCategory(category);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "分类ID") @PathVariable Long id) {
        try {
            boolean success = categoryService.deleteCategory(id);
            return success ? Result.success("删除成功", true) : Result.fail("删除失败");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "批量启用/禁用分类")
    @PutMapping("/batch/status")
    public Result<Boolean> batchUpdateStatus(
            @RequestBody List<Long> ids,
            @Parameter(description = "状态 0-禁用 1-启用") @RequestParam Integer status) {
        boolean success = categoryService.batchUpdateStatus(ids, status);
        return success ? Result.success("操作成功", true) : Result.fail("操作失败");
    }
}
