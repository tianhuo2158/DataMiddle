package com.platform.module.integration.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.result.Result;
import com.platform.module.integration.adapter.IntegrationAdapterFactory;
import com.platform.module.integration.entity.IntegrationConfig;
import com.platform.module.integration.mapper.IntegrationConfigMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 集成对接管理 Controller
 * 提供运维人员管理 WMS/OMS/POS/TMS 供应商配置的接口
 */
@Slf4j
@RestController
@RequestMapping("/integration/config")
@Tag(name = "集成对接管理", description = "管理WMS/OMS/POS/TMS供应商接入配置")
public class IntegrationConfigController {

    @Autowired
    private IntegrationConfigMapper configMapper;

    @Autowired
    private IntegrationAdapterFactory adapterFactory;

    @GetMapping("/list")
    @Operation(summary = "查询集成配置列表")
    public Result<List<IntegrationConfig>> list(
            @RequestParam(required = false) String systemType) {
        LambdaQueryWrapper<IntegrationConfig> wrapper = new LambdaQueryWrapper<IntegrationConfig>()
                .eq(IntegrationConfig::getIsDeleted, 0)
                .eq(systemType != null, IntegrationConfig::getSystemType, systemType)
                .orderByAsc(IntegrationConfig::getSystemType)
                .orderByDesc(IntegrationConfig::getStatus);
        return Result.success("查询成功", configMapper.selectList(wrapper));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询单个配置详情")
    public Result<IntegrationConfig> getById(@PathVariable Long id) {
        return Result.success("查询成功", configMapper.selectById(id));
    }

    @PostMapping("/save")
    @Operation(summary = "新增或更新集成配置")
    public Result<Void> save(@RequestBody IntegrationConfig config) {
        if (config.getId() == null) {
            config.setCreateTime(LocalDateTime.now());
            config.setIsDeleted(0);
            configMapper.insert(config);
        } else {
            config.setUpdateTime(LocalDateTime.now());
            configMapper.updateById(config);
        }
        // 刷新适配器缓存
        adapterFactory.reload();
        return Result.success("保存成功", null);
    }

    @PutMapping("/{id}/enable")
    @Operation(summary = "启用指定配置（同类型其他配置自动禁用）")
    public Result<Void> enable(@PathVariable Long id) {
        IntegrationConfig target = configMapper.selectById(id);
        if (target == null) return Result.fail("配置不存在");

        // 同 systemType 下只能一个启用，先禁用其他
        IntegrationConfig disableOthers = new IntegrationConfig();
        disableOthers.setStatus(0);
        configMapper.update(disableOthers, new LambdaQueryWrapper<IntegrationConfig>()
                .eq(IntegrationConfig::getSystemType, target.getSystemType())
                .eq(IntegrationConfig::getIsDeleted, 0)
                .ne(IntegrationConfig::getId, id));

        // 启用当前
        target.setStatus(1);
        target.setUpdateTime(LocalDateTime.now());
        configMapper.updateById(target);

        // 刷新缓存
        adapterFactory.reload();
        log.info("[集成配置] 已切换 {} 供应商为: {}", target.getSystemType(), target.getProviderName());
        return Result.success("已启用：" + target.getProviderName(), null);
    }

    @PutMapping("/{id}/disable")
    @Operation(summary = "禁用指定配置")
    public Result<Void> disable(@PathVariable Long id) {
        IntegrationConfig config = new IntegrationConfig();
        config.setId(id);
        config.setStatus(0);
        config.setUpdateTime(LocalDateTime.now());
        configMapper.updateById(config);
        adapterFactory.reload();
        return Result.success("已禁用", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除配置（逻辑删除）")
    public Result<Void> delete(@PathVariable Long id) {
        IntegrationConfig config = new IntegrationConfig();
        config.setId(id);
        config.setIsDeleted(1);
        config.setStatus(0);
        config.setUpdateTime(LocalDateTime.now());
        configMapper.updateById(config);
        adapterFactory.reload();
        return Result.success("删除成功", null);
    }

    @PostMapping("/test/{systemType}")
    @Operation(summary = "测试指定系统类型的连通性")
    public Result<Map<String, Object>> testConnection(@PathVariable String systemType) {
        long start = System.currentTimeMillis();
        boolean ok = adapterFactory.testConnection(systemType);
        long cost = System.currentTimeMillis() - start;
        IntegrationConfig config = adapterFactory.getActiveConfig(systemType);
        String providerName = config != null ? config.getProviderName() : "未配置";
        Map<String, Object> result = Map.of(
                "systemType", systemType,
                "providerName", providerName,
                "connected", ok,
                "costMs", cost,
                "message", ok ? "连接正常" : "连接失败，请检查API地址和密钥配置"
        );
        return Result.success(ok ? "连接正常" : "连接失败", result);
    }

    @GetMapping("/adapters")
    @Operation(summary = "查询系统中已注册的所有Adapter实现")
    public Result<Map<String, List<String>>> getRegisteredAdapters() {
        return Result.success("查询成功", adapterFactory.getAllAdapters());
    }

    @PostMapping("/reload")
    @Operation(summary = "刷新适配器缓存（切换供应商后调用）")
    public Result<Void> reload() {
        adapterFactory.reload();
        return Result.success("缓存已刷新，新配置立即生效", null);
    }
}
