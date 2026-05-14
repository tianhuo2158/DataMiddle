package com.platform.module.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.dto.ProductDTO;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.service.ProductService;
import com.platform.module.masterdata.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商品主数据管理控制器
 *
 * @author platform
 * @since 2026-01-02
 */
@Tag(name = "商品主数据管理")
@RestController
@RequestMapping("/masterdata/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "分页查询商品列表")
    @GetMapping("/page")
    public Result<IPage<ProductVO>> pageList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "商品名称") @RequestParam(required = false) String productName,
            @Parameter(description = "商品类型") @RequestParam(required = false) String productType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        Page<Product> page = new Page<>(current, size);
        IPage<ProductVO> result = productService.pageList(page, productName, productType, status);
        return Result.success(result);
    }

    @Operation(summary = "根据ID查询商品详情")
    @GetMapping("/{id}")
    public Result<ProductVO> getById(@Parameter(description = "商品ID") @PathVariable Long id) {
        ProductVO vo = productService.getDetailById(id);
        return Result.success(vo);
    }

    @Operation(summary = "根据商品编码查询")
    @GetMapping("/code/{productCode}")
    public Result<ProductVO> getByCode(@Parameter(description = "商品编码") @PathVariable String productCode) {
        ProductVO vo = productService.getByProductCode(productCode);
        return Result.success(vo);
    }

    @Operation(summary = "创建商品")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ProductDTO dto) {
        Long id = productService.createProduct(dto);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "更新商品")
    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody ProductDTO dto) {
        boolean success = productService.updateProduct(dto);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "商品ID") @PathVariable Long id) {
        boolean success = productService.deleteProduct(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }

    @Operation(summary = "批量删除商品")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDelete(@Parameter(description = "商品ID列表") @RequestBody java.util.List<Long> ids) {
        boolean success = productService.removeBatchByIds(ids);
        return success ? Result.success("批量删除成功", true) : Result.fail("批量删除失败");
    }

    @Operation(summary = "批量修改商品状态")
    @PutMapping("/batch/status")
    public Result<Boolean> batchUpdateStatus(
            @Parameter(description = "商品ID列表") @RequestBody java.util.List<Long> ids,
            @Parameter(description = "状态 0-停用 1-启用") @RequestParam Integer status) {
        boolean success = productService.batchUpdateStatus(ids, status);
        return success ? Result.success("批量修改状态成功", true) : Result.fail("批量修改状态失败");
    }

    @Operation(summary = "批量设置商品分类")
    @PutMapping("/batch/category")
    public Result<Boolean> batchUpdateCategory(
            @Parameter(description = "商品ID列表") @RequestBody java.util.List<Long> ids,
            @Parameter(description = "分类") @RequestParam String category) {
        boolean success = productService.batchUpdateCategory(ids, category);
        return success ? Result.success("批量设置分类成功", true) : Result.fail("批量设置分类失败");
    }

    @Operation(summary = "按分类统计商品数量")
    @GetMapping("/statistics/category")
    public Result<java.util.Map<String, Long>> statisticsByCategory() {
        java.util.Map<String, Long> statistics = productService.countByCategory();
        return Result.success(statistics);
    }

    @Operation(summary = "按类型统计商品数量")
    @GetMapping("/statistics/type")
    public Result<java.util.Map<String, Long>> statisticsByType() {
        java.util.Map<String, Long> statistics = productService.countByType();
        return Result.success(statistics);
    }

    @Operation(summary = "获取商品状态统计")
    @GetMapping("/statistics/status")
    public Result<java.util.Map<String, Long>> statisticsByStatus() {
        java.util.Map<String, Long> statistics = productService.countByStatus();
        return Result.success(statistics);
    }

    @Operation(summary = "按价格区间查询商品")
    @GetMapping("/price-range")
    public Result<IPage<ProductVO>> queryByPriceRange(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "最低价格") @RequestParam(required = false) java.math.BigDecimal minPrice,
            @Parameter(description = "最高价格") @RequestParam(required = false) java.math.BigDecimal maxPrice) {
        Page<Product> page = new Page<>(current, size);
        IPage<ProductVO> result = productService.queryByPriceRange(page, minPrice, maxPrice);
        return Result.success(result);
    }

    @Operation(summary = "按法人主体查询商品")
    @GetMapping("/legal-entity/{legalEntityId}")
    public Result<IPage<ProductVO>> queryByLegalEntity(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "法人主体ID") @PathVariable Long legalEntityId) {
        Page<Product> page = new Page<>(current, size);
        IPage<ProductVO> result = productService.queryByLegalEntity(page, legalEntityId);
        return Result.success(result);
    }

    @Operation(summary = "导出商品列表")
    @GetMapping("/export")
    public void exportProducts(
            @Parameter(description = "商品名称") @RequestParam(required = false) String productName,
            @Parameter(description = "商品类型") @RequestParam(required = false) String productType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        productService.exportProducts(productName, productType, status, response);
    }

    @Operation(summary = "下载导入模板")
    @GetMapping("/template")
    public void downloadTemplate(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        productService.downloadTemplate(response);
    }

    @Operation(summary = "批量导入商品")
    @PostMapping("/import")
    public Result<String> importProducts(@Parameter(description = "Excel文件") @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        String message = productService.importProducts(file);
        return Result.success(message);
    }
}
