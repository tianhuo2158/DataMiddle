package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.InventoryCheck;
import com.platform.module.inventory.entity.InventoryCheckItem;
import com.platform.module.inventory.service.InventoryCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 库存盘点管理Controller
 */
@Tag(name = "库存盘点管理")
@RestController
@RequestMapping("/inventory/check")
@RequiredArgsConstructor
public class InventoryCheckController {
    
    private final InventoryCheckService checkService;
    
    @Operation(summary = "分页查询盘点单")
    @GetMapping("/page")
    public Result<Page<InventoryCheck>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            InventoryCheck query) {
        
        Page<InventoryCheck> page = new Page<>(current, size);
        Page<InventoryCheck> result = checkService.pageChecks(page, query);
        
        return Result.success(result);
    }
    
    @Operation(summary = "查询盘点单详情")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        Map<String, Object> result = checkService.getCheckDetail(id);
        return Result.success(result);
    }
    
    @Operation(summary = "创建盘点单")
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> params) {
        Long id = checkService.createCheck(params);
        return Result.success(id);
    }
    
    @Operation(summary = "开始盘点")
    @PostMapping("/{id}/start")
    public Result<Boolean> start(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Long checkerId = Long.parseLong(params.get("checkerId").toString());
        String checkerName = params.get("checkerName").toString();
        
        Boolean result = checkService.startCheck(id, checkerId, checkerName);
        return Result.success(result);
    }
    
    @Operation(summary = "录入盘点结果")
    @PostMapping("/item/record")
    public Result<Boolean> recordResult(@RequestBody List<InventoryCheckItem> items) {
        Boolean result = checkService.recordCheckResult(items);
        return Result.success(result);
    }
    
    @Operation(summary = "完成盘点")
    @PostMapping("/{id}/complete")
    public Result<Boolean> complete(@PathVariable Long id) {
        Boolean result = checkService.completeCheck(id);
        return Result.success(result);
    }
    
    @Operation(summary = "审核盘点单")
    @PostMapping("/{id}/approve")
    public Result<Boolean> approve(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        String reviewResult = params.get("reviewResult").toString();
        String reviewRemark = params.getOrDefault("reviewRemark", "").toString();
        Long reviewerId = Long.parseLong(params.get("reviewerId").toString());
        String reviewerName = params.get("reviewerName").toString();
        
        Boolean result = checkService.approveCheck(id, reviewResult, reviewRemark, reviewerId, reviewerName);
        return Result.success(result);
    }
    
    @Operation(summary = "调整库存")
    @PostMapping("/{id}/adjust")
    public Result<Boolean> adjustInventory(@PathVariable Long id) {
        Boolean result = checkService.adjustInventory(id);
        return Result.success(result);
    }
    
    @Operation(summary = "取消盘点")
    @PostMapping("/{id}/cancel")
    public Result<Boolean> cancel(@PathVariable Long id) {
        Boolean result = checkService.cancelCheck(id);
        return Result.success(result);
    }
    
    @Operation(summary = "查询差异汇总")
    @GetMapping("/{id}/diff-summary")
    public Result<Map<String, Object>> diffSummary(@PathVariable Long id) {
        Map<String, Object> result = checkService.getDiffSummary(id);
        return Result.success(result);
    }
}
