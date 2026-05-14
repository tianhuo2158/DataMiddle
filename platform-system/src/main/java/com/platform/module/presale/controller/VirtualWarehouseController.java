package com.platform.module.presale.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.presale.entity.VirtualWarehouse;
import com.platform.module.presale.service.VirtualWarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/presale/warehouse")
@Tag(name = "虚拟仓管理")
public class VirtualWarehouseController {

    @Autowired
    private VirtualWarehouseService warehouseService;

    @GetMapping("/page")
    @Operation(summary = "分页查询虚拟仓列表")
    public Result<IPage<VirtualWarehouse>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String warehouseType) {
        try {
            return Result.success("查询成功",
                    warehouseService.pageWarehouses(new Page<>(pageNum, pageSize), status, warehouseType));
        } catch (Exception e) {
            log.error("查询虚拟仓列表失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/list/active")
    @Operation(summary = "查询所有启用的虚拟仓（带配额统计）")
    public Result<List<Map<String, Object>>> listActiveWithStats() {
        try {
            return Result.success("查询成功", warehouseService.listActiveWithStats());
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询虚拟仓详情")
    public Result<VirtualWarehouse> getDetail(@PathVariable Long id) {
        try {
            VirtualWarehouse wh = warehouseService.getDetail(id);
            return wh != null ? Result.success("查询成功", wh) : Result.fail("虚拟仓不存在");
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/create")
    @Operation(summary = "创建虚拟仓")
    public Result<VirtualWarehouse> create(@RequestBody VirtualWarehouse warehouse) {
        try {
            return Result.success("创建成功", warehouseService.createWarehouse(warehouse));
        } catch (Exception e) {
            log.error("创建虚拟仓失败", e);
            return Result.fail("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新虚拟仓")
    public Result<Void> update(@RequestBody VirtualWarehouse warehouse) {
        try {
            warehouseService.updateWarehouse(warehouse);
            Result<Void> r = Result.success(); r.setMessage("更新成功"); return r;
        } catch (Exception e) {
            return Result.fail("更新失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/status")
    @Operation(summary = "修改虚拟仓状态（ACTIVE/INACTIVE/ARCHIVED）")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            warehouseService.changeStatus(id, status);
            Result<Void> r = Result.success(); r.setMessage("状态已更新为: " + status); return r;
        } catch (Exception e) {
            return Result.fail("操作失败: " + e.getMessage());
        }
    }

    @GetMapping("/health")
    @Operation(summary = "虚拟仓健康检查大盘（配额使用率/告警）")
    public Result<List<Map<String, Object>>> healthCheck() {
        try {
            return Result.success("查询成功", warehouseService.healthCheck());
        } catch (Exception e) {
            log.error("健康检查失败", e);
            return Result.fail("检查失败: " + e.getMessage());
        }
    }
}
