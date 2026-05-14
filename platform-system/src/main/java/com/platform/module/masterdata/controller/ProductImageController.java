package com.platform.module.masterdata.controller;

import com.platform.common.result.Result;
import com.platform.module.masterdata.entity.ProductImage;
import com.platform.module.masterdata.service.ProductImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品图片管理控制器
 */
@Tag(name = "商品图片管理")
@RestController
@RequestMapping("/masterdata/product-image")
@RequiredArgsConstructor
public class ProductImageController {

    private final ProductImageService imageService;

    @Operation(summary = "查询商品所有图片")
    @GetMapping("/{productId}")
    public Result<List<ProductImage>> listByProductId(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        return Result.success(imageService.listByProductId(productId));
    }

    @Operation(summary = "新增图片")
    @PostMapping
    public Result<Long> create(@RequestBody ProductImage image) {
        Long id = imageService.createImage(image);
        return Result.success("新增成功", id);
    }

    @Operation(summary = "批量新增图片")
    @PostMapping("/batch/{productId}")
    public Result<Boolean> batchCreate(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @RequestBody List<ProductImage> images) {
        boolean success = imageService.batchCreateImages(productId, images);
        return success ? Result.success("批量新增成功", true) : Result.fail("批量新增失败");
    }

    @Operation(summary = "设置主图")
    @PutMapping("/main/{productId}/{imageId}")
    public Result<Boolean> setMain(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "图片ID") @PathVariable Long imageId) {
        boolean success = imageService.setMainImage(productId, imageId);
        return success ? Result.success("设置成功", true) : Result.fail("设置失败");
    }

    @Operation(summary = "删除图片")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "图片ID") @PathVariable Long id) {
        boolean success = imageService.deleteImage(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }

    @Operation(summary = "删除商品所有图片")
    @DeleteMapping("/product/{productId}")
    public Result<Boolean> deleteByProductId(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        boolean success = imageService.deleteByProductId(productId);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }
}
