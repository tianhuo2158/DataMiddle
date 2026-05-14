package com.platform.module.mall.controller;

import com.platform.common.result.Result;
import com.platform.module.masterdata.entity.ProductCategory;
import com.platform.module.masterdata.entity.ProductSku;
import com.platform.module.masterdata.service.ProductCategoryService;
import com.platform.module.masterdata.service.ProductSkuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商城端 - 商品分类与SKU查询 Controller
 * 供前端展示使用，只读接口
 */
@Slf4j
@RestController
@RequestMapping("/mall/catalog")
@RequiredArgsConstructor
@Tag(name = "商城分类与SKU", description = "商城端分类树、按分类查商品、SKU规格查询")
public class MallCatalogController {

    private final ProductCategoryService categoryService;
    private final ProductSkuService productSkuService;

    /**
     * 获取商品分类树（全部启用的分类）
     */
    @GetMapping("/category/tree")
    @Operation(summary = "获取商品分类树")
    public Result<List<ProductCategory>> categoryTree() {
        log.info("查询商品分类树");
        List<ProductCategory> tree = categoryService.listTree();
        return Result.success(tree);
    }

    /**
     * 获取顶级分类（一级分类列表）
     */
    @GetMapping("/category/top")
    @Operation(summary = "获取一级分类列表")
    public Result<List<ProductCategory>> topCategories() {
        log.info("查询一级分类列表");
        List<ProductCategory> list = categoryService.listByParentId(0L);
        return Result.success(list);
    }

    /**
     * 获取子分类列表
     */
    @GetMapping("/category/children/{parentId}")
    @Operation(summary = "获取子分类列表")
    public Result<List<ProductCategory>> childCategories(
            @Parameter(description = "父分类ID", required = true)
            @PathVariable Long parentId) {
        log.info("查询子分类: parentId={}", parentId);
        List<ProductCategory> list = categoryService.listByParentId(parentId);
        return Result.success(list);
    }

    /**
     * 获取商品的SKU规格列表
     */
    @GetMapping("/sku/list/{productId}")
    @Operation(summary = "获取商品SKU规格列表")
    public Result<List<ProductSku>> skuList(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long productId) {
        log.info("查询商品SKU: productId={}", productId);
        List<ProductSku> skuList = productSkuService.listByProductId(productId);
        return Result.success(skuList);
    }

    /**
     * 获取SKU详情
     */
    @GetMapping("/sku/{skuId}")
    @Operation(summary = "获取SKU详情")
    public Result<ProductSku> skuDetail(
            @Parameter(description = "SKU ID", required = true)
            @PathVariable Long skuId) {
        log.info("查询SKU详情: skuId={}", skuId);
        ProductSku sku = productSkuService.getById(skuId);
        if (sku == null) {
            return Result.fail("SKU不存在");
        }
        return Result.success(sku);
    }
}
