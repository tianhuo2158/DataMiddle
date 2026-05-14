package com.platform.module.quality.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.quality.entity.QualityItemConfig;
import com.platform.module.quality.mapper.QualityItemConfigMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * 质检项配置Controller
 */
@Tag(name = "质检项配置", description = "质检项配置管理")
@RestController
@RequestMapping("/quality/config")
@RequiredArgsConstructor
public class QualityItemConfigController {

    private final QualityItemConfigService configService;

    /**
     * 获取所有启用的质检项
     */
    @GetMapping("/active")
    @Operation(summary = "获取所有启用的质检项")
    public Result<List<QualityItemConfig>> getActiveConfigs() {
        List<QualityItemConfig> configs = configService.lambdaQuery()
                .eq(QualityItemConfig::getIsActive, 1)
                .orderByAsc(QualityItemConfig::getSortOrder)
                .list();
        return Result.success(configs);
    }

    /**
     * 分页查询质检项配置
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询质检项配置")
    public Result<IPage<QualityItemConfig>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "项目类型") @RequestParam(required = false) Integer itemType
    ) {
        Page<QualityItemConfig> page = new Page<>(pageNum, pageSize);
        IPage<QualityItemConfig> result = configService.lambdaQuery()
                .eq(itemType != null, QualityItemConfig::getItemType, itemType)
                .orderByAsc(QualityItemConfig::getSortOrder)
                .page(page);
        return Result.success(result);
    }

    /**
     * 新增质检项配置
     */
    @PostMapping
    @Operation(summary = "新增质检项配置")
    public Result<QualityItemConfig> create(@RequestBody QualityItemConfig config) {
        configService.save(config);
        return Result.success(config);
    }

    /**
     * 更新质检项配置
     */
    @PutMapping("/{configId}")
    @Operation(summary = "更新质检项配置")
    public Result<Void> update(
            @Parameter(description = "配置ID") @PathVariable Long configId,
            @RequestBody QualityItemConfig config
    ) {
        config.setConfigId(configId);
        configService.updateById(config);
        return Result.success();
    }

    /**
     * 启用/禁用质检项
     */
    @PutMapping("/{configId}/active")
    @Operation(summary = "启用/禁用质检项")
    public Result<Void> updateActive(
            @Parameter(description = "配置ID") @PathVariable Long configId,
            @Parameter(description = "是否启用:1启用,0禁用") @RequestParam Integer isActive
    ) {
        QualityItemConfig config = new QualityItemConfig();
        config.setConfigId(configId);
        config.setIsActive(isActive);
        configService.updateById(config);
        return Result.success();
    }

    /**
     * 删除质检项配置
     */
    @DeleteMapping("/{configId}")
    @Operation(summary = "删除质检项配置")
    public Result<Void> delete(@Parameter(description = "配置ID") @PathVariable Long configId) {
        configService.removeById(configId);
        return Result.success();
    }

    // 内部Service类
    @org.springframework.stereotype.Service
    static class QualityItemConfigService extends ServiceImpl<QualityItemConfigMapper, QualityItemConfig> 
            implements IService<QualityItemConfig> {
    }
}
