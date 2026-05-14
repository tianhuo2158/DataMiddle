package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.InventoryTransfer;
import com.platform.module.inventory.service.InventoryTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 库存调拨管理Controller
 */
@Slf4j
@Tag(name = "库存调拨管理", description = "库存调拨管理相关接口")
@RestController
@RequestMapping("/inventory/transfer")
public class InventoryTransferController {
    
    @Autowired
    private InventoryTransferService transferService;
    
    /**
     * 1. 创建调拨单
     */
    @Operation(summary = "创建调拨单", description = "创建新的库存调拨单")
    @PostMapping
    public Result<Long> createTransfer(@RequestBody Map<String, Object> params) {
        try {
            Long transferId = transferService.createTransfer(params);
            return Result.success("创建调拨单成功", transferId);
        } catch (Exception e) {
            log.error("创建调拨单失败", e);
            return Result.error("创建调拨单失败：" + e.getMessage());
        }
    }
    
    /**
     * 2. 查询调拨单列表（分页）
     */
    @Operation(summary = "查询调拨单列表", description = "分页查询调拨单列表")
    @GetMapping("/page")
    public Result<Page<InventoryTransfer>> pageTransfers(@RequestParam Map<String, Object> params) {
        try {
            Page<InventoryTransfer> page = transferService.pageTransfers(params);
            return Result.success(page);
        } catch (Exception e) {
            log.error("查询调拨单列表失败", e);
            return Result.error("查询调拨单列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 3. 查询调拨单详情
     */
    @Operation(summary = "查询调拨单详情", description = "根据ID查询调拨单详情（包含明细）")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getTransferDetail(@PathVariable Long id) {
        try {
            Map<String, Object> detail = transferService.getTransferDetail(id);
            return Result.success(detail);
        } catch (Exception e) {
            log.error("查询调拨单详情失败", e);
            return Result.error("查询调拨单详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 4. 审核调拨单
     */
    @Operation(summary = "审核调拨单", description = "审核调拨单（通过/驳回）")
    @PostMapping("/{id}/approve")
    public Result<Boolean> approveTransfer(@PathVariable Long id, 
                                          @RequestBody Map<String, Object> params) {
        try {
            Boolean result = transferService.approveTransfer(id, params);
            return Result.success("审核调拨单成功", result);
        } catch (Exception e) {
            log.error("审核调拨单失败", e);
            return Result.error("审核调拨单失败：" + e.getMessage());
        }
    }
    
    /**
     * 5. 执行调出
     */
    @Operation(summary = "执行调出", description = "执行调出操作（减少调出仓库库存）")
    @PostMapping("/{id}/out")
    public Result<Boolean> executeOut(@PathVariable Long id) {
        try {
            Boolean result = transferService.executeOut(id);
            return Result.success("执行调出成功", result);
        } catch (Exception e) {
            log.error("执行调出失败", e);
            return Result.error("执行调出失败：" + e.getMessage());
        }
    }
    
    /**
     * 6. 更新物流信息
     */
    @Operation(summary = "更新物流信息", description = "更新调拨单的物流信息")
    @PutMapping("/{id}/logistics")
    public Result<Boolean> updateLogistics(@PathVariable Long id, 
                                          @RequestBody Map<String, Object> params) {
        try {
            Boolean result = transferService.updateLogistics(id, params);
            return Result.success("更新物流信息成功", result);
        } catch (Exception e) {
            log.error("更新物流信息失败", e);
            return Result.error("更新物流信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 7. 确认到达
     */
    @Operation(summary = "确认到达", description = "确认货物已到达目的地仓库")
    @PostMapping("/{id}/arrive")
    public Result<Boolean> confirmArrival(@PathVariable Long id) {
        try {
            Boolean result = transferService.confirmArrival(id);
            return Result.success("确认到达成功", result);
        } catch (Exception e) {
            log.error("确认到达失败", e);
            return Result.error("确认到达失败：" + e.getMessage());
        }
    }
    
    /**
     * 8. 执行入库
     */
    @Operation(summary = "执行入库", description = "执行入库操作（增加调入仓库库存）")
    @PostMapping("/{id}/in")
    public Result<Boolean> executeIn(@PathVariable Long id, 
                                     @RequestBody List<Map<String, Object>> items) {
        try {
            Boolean result = transferService.executeIn(id, items);
            return Result.success("执行入库成功", result);
        } catch (Exception e) {
            log.error("执行入库失败", e);
            return Result.error("执行入库失败：" + e.getMessage());
        }
    }
    
    /**
     * 9. 取消调拨单
     */
    @Operation(summary = "取消调拨单", description = "取消调拨单（已入库的不能取消）")
    @PostMapping("/{id}/cancel")
    public Result<Boolean> cancelTransfer(@PathVariable Long id) {
        try {
            Boolean result = transferService.cancelTransfer(id);
            return Result.success("取消调拨单成功", result);
        } catch (Exception e) {
            log.error("取消调拨单失败", e);
            return Result.error("取消调拨单失败：" + e.getMessage());
        }
    }
    
    /**
     * 10. 查询在途库存
     */
    @Operation(summary = "查询在途库存", description = "查询指定仓库的在途库存")
    @GetMapping("/in-transit")
    public Result<List<Map<String, Object>>> getInTransitInventory(
            @RequestParam Long warehouseId) {
        try {
            List<Map<String, Object>> result = transferService.getInTransitInventory(warehouseId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询在途库存失败", e);
            return Result.error("查询在途库存失败：" + e.getMessage());
        }
    }
}
