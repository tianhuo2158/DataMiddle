package com.platform.module.production.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.production.entity.ProductBase;
import com.platform.module.production.service.ProductBaseService;
import com.platform.module.production.vo.ProductBaseVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 生产环境商品基础数据API
 * 
 * @author platform
 * @since 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/production/product")
@Tag(name = "生产商品管理", description = "生产环境商品基础数据接口")
public class ProductBaseController {

    @Autowired
    private ProductBaseService productBaseService;

    /**
     * 分页查询商品列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询商品列表", description = "支持关键词搜索（商品名称、编码、助记码）")
    public Result<IPage<ProductBaseVO>> getProductPage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        
        log.info("查询商品列表 - 页码: {}, 每页: {}, 关键词: {}", current, size, keyword);
        
        Page<ProductBase> page = new Page<>(current, size);
        IPage<ProductBase> productPage = productBaseService.getProductPage(page, keyword);
        
        // 转换为VO
        IPage<ProductBaseVO> voPage = productPage.convert(this::convertToVO);
        
        return Result.success(voPage);
    }

    /**
     * 根据商品编码查询
     */
    @GetMapping("/code/{productCode}")
    @Operation(summary = "根据商品编码查询", description = "查询指定商品编码的详细信息")
    public Result<ProductBaseVO> getByProductCode(
            @Parameter(description = "商品编码") @PathVariable String productCode) {
        
        log.info("查询商品 - 编码: {}", productCode);
        
        ProductBase product = productBaseService.getByProductCode(productCode);
        
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        return Result.success(convertToVO(product));
    }

    /**
     * 根据条码查询商品
     */
    @GetMapping("/barcode/{barcode}")
    @Operation(summary = "根据条码查询商品", description = "支持国际条码、商品条码、销售条码")
    public Result<ProductBaseVO> getByBarcode(
            @Parameter(description = "条码") @PathVariable String barcode) {
        
        log.info("查询商品 - 条码: {}", barcode);
        
        ProductBase product = productBaseService.getByBarcode(barcode);
        
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        return Result.success(convertToVO(product));
    }

    /**
     * 搜索商品
     */
    @GetMapping("/search")
    @Operation(summary = "搜索商品", description = "模糊搜索商品名称、编码、助记码")
    public Result<List<ProductBaseVO>> searchProducts(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "返回数量限制") @RequestParam(defaultValue = "20") Integer limit) {
        
        log.info("搜索商品 - 关键词: {}, 限制: {}", keyword, limit);
        
        List<ProductBase> products = productBaseService.searchProducts(keyword, limit);
        
        List<ProductBaseVO> voList = products.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return Result.success(voList);
    }

    /**
     * 查询所有启用的商品
     */
    @GetMapping("/enabled")
    @Operation(summary = "查询所有启用的商品", description = "获取所有状态为启用的商品")
    public Result<List<ProductBaseVO>> getEnabledProducts() {
        
        log.info("查询所有启用的商品");
        
        List<ProductBase> products = productBaseService.getEnabledProducts();
        
        List<ProductBaseVO> voList = products.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return Result.success(voList);
    }

    /**
     * 根据分类查询商品
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "根据分类查询商品", description = "查询指定分类的所有商品")
    public Result<List<ProductBaseVO>> getByCategory(
            @Parameter(description = "商品类别") @PathVariable String category) {
        
        log.info("查询商品 - 分类: {}", category);
        
        List<ProductBase> products = productBaseService.getByCategory(category);
        
        List<ProductBaseVO> voList = products.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return Result.success(voList);
    }

    /**
     * 根据品牌查询商品
     */
    @GetMapping("/brand/{brand}")
    @Operation(summary = "根据品牌查询商品", description = "查询指定品牌的所有商品")
    public Result<List<ProductBaseVO>> getByBrand(
            @Parameter(description = "品牌") @PathVariable String brand) {
        
        log.info("查询商品 - 品牌: {}", brand);
        
        List<ProductBase> products = productBaseService.getByBrand(brand);
        
        List<ProductBaseVO> voList = products.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return Result.success(voList);
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/detail/{productCode}")
    @Operation(summary = "获取商品详情", description = "获取商品的完整信息")
    public Result<ProductBase> getProductDetail(
            @Parameter(description = "商品编码") @PathVariable String productCode) {
        
        log.info("获取商品详情 - 编码: {}", productCode);
        
        ProductBase product = productBaseService.getProductDetail(productCode);
        
        if (product == null) {
            return Result.error("商品不存在");
        }
        
        return Result.success(product);
    }

    /**
     * Entity转VO
     */
    private ProductBaseVO convertToVO(ProductBase entity) {
        ProductBaseVO vo = new ProductBaseVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
