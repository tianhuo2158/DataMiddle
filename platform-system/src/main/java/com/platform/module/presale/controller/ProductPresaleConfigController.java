package com.platform.module.presale.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.presale.entity.ProductPresaleConfig;
import com.platform.module.presale.service.ProductPresaleConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/presale/product-config")
@Tag(name = "预售商品配置管理")
public class ProductPresaleConfigController {

    @Autowired
    private ProductPresaleConfigService configService;

    @GetMapping("/page")
    @Operation(summary = "分页查询预售商品配置")
    public Result<IPage<ProductPresaleConfig>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String keyword) {
        try {
            return Result.success("查询成功",
                    configService.page(new Page<>(pageNum, pageSize), activityId, keyword));
        } catch (Exception e) {
            log.error("分页查询预售商品配置失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/list/{activityId}")
    @Operation(summary = "查询活动下所有有效商品配置")
    public Result<List<ProductPresaleConfig>> listByActivity(@PathVariable Long activityId) {
        try {
            return Result.success("查询成功", configService.listByActivity(activityId));
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/detail")
    @Operation(summary = "按活动+商品查询配置")
    public Result<ProductPresaleConfig> getDetail(
            @RequestParam Long activityId,
            @RequestParam Long productId) {
        try {
            ProductPresaleConfig config = configService.getByActivityAndProduct(activityId, productId);
            return config != null ? Result.success("查询成功", config) : Result.fail("配置不存在");
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/create")
    @Operation(summary = "创建预售商品配置")
    public Result<ProductPresaleConfig> create(@RequestBody ProductPresaleConfig config) {
        try {
            return Result.success("创建成功", configService.createConfig(config));
        } catch (Exception e) {
            log.error("创建预售商品配置失败", e);
            return Result.fail("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新预售商品配置")
    public Result<Void> update(@RequestBody ProductPresaleConfig config) {
        try {
            configService.updateConfig(config);
            Result<Void> r = Result.success();
            r.setMessage("更新成功");
            return r;
        } catch (Exception e) {
            log.error("更新预售商品配置失败", e);
            return Result.fail("更新失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "停用预售商品配置")
    public Result<Void> deactivate(@PathVariable Long id) {
        try {
            configService.deactivateConfig(id);
            Result<Void> r = Result.success();
            r.setMessage("已停用");
            return r;
        } catch (Exception e) {
            return Result.fail("停用失败: " + e.getMessage());
        }
    }
}
