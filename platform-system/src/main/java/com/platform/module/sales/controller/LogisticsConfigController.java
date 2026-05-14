package com.platform.module.sales.controller;

import com.platform.common.result.Result;
import com.platform.module.sales.entity.LogisticsConfig;
import com.platform.module.sales.service.LogisticsConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 物流配置Controller
 *
 * @author Platform
 * @date 2026-02-10
 */
@Slf4j
@RestController
@RequestMapping("/sales/logistics/config")
@Tag(name = "Phase3-Day3-物流配置管理")
public class LogisticsConfigController {

    @Resource
    private LogisticsConfigService configService;

    @GetMapping("/list")
    @Operation(summary = "查询物流公司列表")
    public Result<List<LogisticsConfig>> listAll() {
        List<LogisticsConfig> configs = configService.list();
        return Result.success("Query successful", configs);
    }

    @GetMapping("/enabled")
    @Operation(summary = "查询启用的物流公司")
    public Result<List<LogisticsConfig>> listEnabled() {
        List<LogisticsConfig> configs = configService.listEnabled();
        return Result.success("Query successful", configs);
    }

    @GetMapping("/{code}")
    @Operation(summary = "根据编码查询物流配置")
    public Result<LogisticsConfig> getByCode(@PathVariable String code) {
        LogisticsConfig config = configService.getByCode(code);
        return Result.success("Query successful", config);
    }

    @PostMapping("/create")
    @Operation(summary = "创建物流配置")
    public Result<Long> create(@RequestBody LogisticsConfig config) {
        boolean success = configService.save(config);
        if (success) {
            return Result.success("Config created successfully", config.getId());
        }
        return Result.fail("Failed to create config");
    }

    @PutMapping("/update")
    @Operation(summary = "更新物流配置")
    public Result<Void> update(@RequestBody LogisticsConfig config) {
        boolean success = configService.updateById(config);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Config updated successfully");
            return result;
        }
        return Result.fail("Failed to update config");
    }
}
