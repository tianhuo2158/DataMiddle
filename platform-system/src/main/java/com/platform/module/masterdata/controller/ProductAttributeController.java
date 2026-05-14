package com.platform.module.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.entity.ProductAttribute;
import com.platform.module.masterdata.entity.ProductAttributeValue;
import com.platform.module.masterdata.service.ProductAttributeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品属性管理控制器
 */
@Tag(name = "商品属性管理")
@RestController
@RequestMapping("/masterdata/attribute")
@RequiredArgsConstructor
public class ProductAttributeController {

    private final ProductAttributeService attributeService;

    @Operation(summary = "分页查询属性列表")
    @GetMapping("/page")
    public Result<IPage<ProductAttribute>> pageList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "属性名称") @RequestParam(required = false) String attrName,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<ProductAttribute> page = new Page<>(current, size);
        return Result.success(attributeService.pageList(page, attrName, categoryId, status));
    }

    @Operation(summary = "根据分类ID查询属性列表")
    @GetMapping("/list/{categoryId}")
    public Result<List<ProductAttribute>> listByCategoryId(
            @Parameter(description = "分类ID") @PathVariable Long categoryId) {
        return Result.success(attributeService.listByCategoryId(categoryId));
    }

    @Operation(summary = "根据ID查询属性详情")
    @GetMapping("/{id}")
    public Result<ProductAttribute> getById(@Parameter(description = "属性ID") @PathVariable Long id) {
        return Result.success(attributeService.getById(id));
    }

    @Operation(summary = "创建属性")
    @PostMapping
    public Result<Long> create(@RequestBody ProductAttribute attribute) {
        Long id = attributeService.createAttribute(attribute);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "更新属性")
    @PutMapping
    public Result<Boolean> update(@RequestBody ProductAttribute attribute) {
        boolean success = attributeService.updateAttribute(attribute);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除属性（同时删除属性值）")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "属性ID") @PathVariable Long id) {
        boolean success = attributeService.deleteAttribute(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }

    // ====== 属性值相关接口 ======

    @Operation(summary = "查询属性的所有属性值")
    @GetMapping("/{attributeId}/values")
    public Result<List<ProductAttributeValue>> listValues(
            @Parameter(description = "属性ID") @PathVariable Long attributeId) {
        return Result.success(attributeService.listValuesByAttributeId(attributeId));
    }

    @Operation(summary = "新增属性值")
    @PostMapping("/value")
    public Result<Long> createValue(@RequestBody ProductAttributeValue value) {
        Long id = attributeService.createAttributeValue(value);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "批量新增属性值")
    @PostMapping("/{attributeId}/values/batch")
    public Result<Boolean> batchCreateValues(
            @Parameter(description = "属性ID") @PathVariable Long attributeId,
            @Parameter(description = "属性值列表") @RequestBody List<String> values) {
        boolean success = attributeService.batchCreateValues(attributeId, values);
        return success ? Result.success("批量添加成功", true) : Result.fail("批量添加失败");
    }

    @Operation(summary = "更新属性值")
    @PutMapping("/value")
    public Result<Boolean> updateValue(@RequestBody ProductAttributeValue value) {
        boolean success = attributeService.updateAttributeValue(value);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除属性值")
    @DeleteMapping("/value/{id}")
    public Result<Boolean> deleteValue(@Parameter(description = "属性值ID") @PathVariable Long id) {
        boolean success = attributeService.deleteAttributeValue(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }
}
