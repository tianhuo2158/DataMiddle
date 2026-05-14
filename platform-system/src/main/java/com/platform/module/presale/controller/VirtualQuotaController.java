package com.platform.module.presale.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.presale.entity.QuotaDeductLog;
import com.platform.module.presale.entity.VirtualWarehouseQuota;
import com.platform.module.presale.entity.FestivalActivityTemplate;
import com.platform.module.presale.mapper.FestivalActivityTemplateMapper;
import com.platform.module.presale.service.QuotaDashboardPushService;
import com.platform.module.presale.service.VirtualQuotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/presale/quota")
@Tag(name = "虚拟仓配额管理")
public class VirtualQuotaController {

    @Autowired
    private VirtualQuotaService virtualQuotaService;
    @Autowired
    private FestivalActivityTemplateMapper festivalTemplateMapper;
    @Autowired(required = false)
    private QuotaDashboardPushService quotaDashboardPushService;

    @GetMapping("/page")
    @Operation(summary = "分页查询配额列表")
    public Result<IPage<VirtualWarehouseQuota>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long activityId) {
        try {
            return Result.success("查询成功",
                    virtualQuotaService.pageQuota(new Page<>(pageNum, pageSize), warehouseId, activityId));
        } catch (Exception e) {
            log.error("查询配额失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/activity/{activityId}")
    @Operation(summary = "查询活动下所有商品配额")
    public Result<List<VirtualWarehouseQuota>> listByActivity(@PathVariable Long activityId) {
        try {
            return Result.success("查询成功", virtualQuotaService.listByActivity(activityId));
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/available")
    @Operation(summary = "查询可用配额")
    public Result<Map<String, Object>> getAvailable(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam Long activityId) {
        try {
            int available = virtualQuotaService.getAvailableQuota(warehouseId, productId, activityId);
            Map<String, Object> data = new HashMap<>();
            data.put("warehouseId", warehouseId);
            data.put("productId", productId);
            data.put("activityId", activityId);
            data.put("availableQuota", available);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "追加配额（运营加量）")
    public Result<Void> addQuota(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam Long activityId,
            @RequestParam Integer addQty) {
        try {
            virtualQuotaService.addQuota(warehouseId, productId, activityId, addQty);
            Result<Void> r1 = Result.success(); r1.setMessage("配额追加成功"); return r1;
        } catch (Exception e) {
            log.error("追加配额失败", e);
            return Result.fail("追加失败: " + e.getMessage());
        }
    }

    @PostMapping("/init")
    @Operation(summary = "初始化/同步配额到Redis")
    public Result<Void> initQuota(
            @RequestParam Long warehouseId,
            @RequestParam Long productId,
            @RequestParam Long activityId,
            @RequestParam Integer totalQty) {
        try {
            virtualQuotaService.initQuota(warehouseId, productId, activityId, totalQty);
            Result<Void> r2 = Result.success(); r2.setMessage("配额初始化成功"); return r2;
        } catch (Exception e) {
            return Result.fail("初始化失败: " + e.getMessage());
        }
    }

    @PostMapping("/reconcile")
    @Operation(summary = "手动触发Redis-DB配额对账")
    public Result<Void> reconcile() {
        try {
            virtualQuotaService.reconcileQuota();
            Result<Void> r3 = Result.success(); r3.setMessage("对账完成"); return r3;
        } catch (Exception e) {
            return Result.fail("对账失败: " + e.getMessage());
        }
    }

    // ====== 节日模板 ======

    @GetMapping("/festival/templates")
    @Operation(summary = "查询节日活动模板列表")
    public Result<List<FestivalActivityTemplate>> listFestivalTemplates(
            @RequestParam(required = false) String festivalType) {
        try {
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FestivalActivityTemplate> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FestivalActivityTemplate>()
                            .eq(FestivalActivityTemplate::getIsEnabled, 1)
                            .eq(festivalType != null && !festivalType.isBlank(),
                                    FestivalActivityTemplate::getFestivalType, festivalType)
                            .orderByAsc(FestivalActivityTemplate::getFestivalCode);
            return Result.success("查询成功", festivalTemplateMapper.selectList(wrapper));
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/festival/template/{festivalCode}")
    @Operation(summary = "查询节日模板详情")
    public Result<FestivalActivityTemplate> getFestivalTemplate(@PathVariable String festivalCode) {
        try {
            FestivalActivityTemplate template = festivalTemplateMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FestivalActivityTemplate>()
                            .eq(FestivalActivityTemplate::getFestivalCode, festivalCode));
            return template != null ? Result.success("查询成功", template) : Result.fail("模板不存在");
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ====== 扣减流水 ======

    @GetMapping("/logs/page")
    @Operation(summary = "分页查询配额操作流水")
    public Result<IPage<QuotaDeductLog>> logsPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String opType) {
        try {
            return Result.success("查询成功",
                    virtualQuotaService.pageDeductLogs(
                            new Page<>(pageNum, pageSize),
                            warehouseId, productId, activityId, opType));
        } catch (Exception e) {
            log.error("查询配额流水失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ====== 批量分配 ======

    @PostMapping("/batch-allocate")
    @Operation(summary = "批量分配配额（活动初始化多商品配额）")
    public Result<Map<String, Object>> batchAllocate(@RequestBody Map<String, Object> req) {
        try {
            Long activityId = ((Number) req.get("activityId")).longValue();
            Long warehouseId = ((Number) req.get("warehouseId")).longValue();
            @SuppressWarnings("unchecked")
            java.util.List<java.util.Map<String, Object>> items =
                    (java.util.List<java.util.Map<String, Object>>) req.get("items");
            int count = virtualQuotaService.batchAllocateQuota(activityId, warehouseId, items);
            Map<String, Object> data = new java.util.HashMap<>();
            data.put("allocatedCount", count);
            data.put("activityId", activityId);
            data.put("warehouseId", warehouseId);
            return Result.success("批量分配成功", data);
        } catch (Exception e) {
            log.error("批量分配配额失败", e);
            return Result.fail("批量分配失败: " + e.getMessage());
        }
    }

    // ====== 配额转移 ======

    @PostMapping("/transfer")
    @Operation(summary = "配额转移（活动间调拨）")
    public Result<Void> transferQuota(@RequestBody Map<String, Object> req) {
        try {
            Long fromActivityId = ((Number) req.get("fromActivityId")).longValue();
            Long toActivityId   = ((Number) req.get("toActivityId")).longValue();
            Long productId      = req.get("productId") != null ? ((Number) req.get("productId")).longValue() : null;
            Long warehouseId    = ((Number) req.get("warehouseId")).longValue();
            int  transferQty    = ((Number) req.get("transferQty")).intValue();
            String operator     = (String) req.getOrDefault("operator", "admin");
            virtualQuotaService.transferQuota(fromActivityId, toActivityId, productId, warehouseId, transferQty, operator);
            Result<Void> r = Result.success(); r.setMessage("配额转移成功"); return r;
        } catch (Exception e) {
            log.error("配额转移失败", e);
            return Result.fail("转移失败: " + e.getMessage());
        }
    }

    // ====== 预警 & 监控 ======

    @GetMapping("/alerts")
    @Operation(summary = "查询预警配额列表（低库存告警）")
    public Result<java.util.List<java.util.Map<String, Object>>> getAlerts(
            @RequestParam(defaultValue = "10") Integer thresholdPercent) {
        try {
            return Result.success("查询成功", virtualQuotaService.getAlertQuotas(thresholdPercent));
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/monitor/dashboard")
    @Operation(summary = "防超卖监控大盘（汇总所有活跃配额使用情况）")
    public Result<java.util.Map<String, Object>> getOversellDashboard() {
        try {
            return Result.success("查询成功", virtualQuotaService.getOversellMonitorDashboard());
        } catch (Exception e) {
            log.error("获取监控大盘失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/sync-redis")
    @Operation(summary = "手动同步所有配额到Redis（启动修复/压测前准备）")
    public Result<Map<String, Object>> syncAllToRedis() {
        try {
            int count = virtualQuotaService.syncAllToRedis();
            Map<String, Object> data = new java.util.HashMap<>();
            data.put("syncedCount", count);
            return Result.success("同步完成", data);
        } catch (Exception e) {
            return Result.fail("同步失败: " + e.getMessage());
        }
    }

    @PostMapping("/dashboard/push")
    @Operation(summary = "手动触发配额大屏WebSocket推送（供测试用）")
    public Result<Void> triggerDashboardPush() {
        try {
            if (quotaDashboardPushService != null) {
                quotaDashboardPushService.pushNow();
            }
            Result<Void> r = Result.success(); r.setMessage("推送已触发"); return r;
        } catch (Exception e) {
            return Result.fail("推送失败: " + e.getMessage());
        }
    }
}
