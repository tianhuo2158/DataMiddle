package com.platform.module.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.system.dto.WarehouseDTO;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.service.WarehouseService;
import com.platform.module.system.vo.WarehouseVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 仓库信息管理控制器
 *
 * @author platform
 * @since 2026-01-02
 */
@Tag(name = "仓库信息管理")
@Slf4j
@RestController
@RequestMapping("/system/warehouse")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @Operation(summary = "分页查询仓库列表")
    @GetMapping("/page")
    public Result<IPage<WarehouseVO>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "仓库名称") @RequestParam(required = false) String warehouseName,
            @Parameter(description = "仓库类型") @RequestParam(required = false) Integer warehouseType,
            @Parameter(description = "法人主体编码") @RequestParam(required = false) String entityCode,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status
    ) {
        Page<Warehouse> page = new Page<>(current, size);
        IPage<WarehouseVO> result = warehouseService.pageList(page, warehouseName, warehouseType, entityCode, status);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "查询所有启用的仓库")
    @GetMapping("/list")
    public Result<List<WarehouseVO>> list() {
        List<WarehouseVO> result = warehouseService.listEnabled();
        return Result.success("查询成功", result);
    }

    @Operation(summary = "根据法人主体查询仓库列表")
    @GetMapping("/list/entity/{entityCode}")
    public Result<List<WarehouseVO>> listByEntity(@Parameter(description = "法人主体编码") @PathVariable String entityCode) {
        List<WarehouseVO> result = warehouseService.listByEntity(entityCode);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "查询仓库详情")
    @GetMapping("/{id}")
    public Result<WarehouseVO> getById(@Parameter(description = "仓库ID") @PathVariable Long id) {
        WarehouseVO vo = warehouseService.getDetailById(id);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "根据仓库编码查询")
    @GetMapping("/code/{warehouseCode}")
    public Result<WarehouseVO> getByCode(@Parameter(description = "仓库编码") @PathVariable String warehouseCode) {
        WarehouseVO vo = warehouseService.getByWarehouseCode(warehouseCode);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "创建仓库")
    @PostMapping
    public Result<Long> create(@RequestBody WarehouseDTO dto) {
        try {
            Long id = warehouseService.createWarehouse(dto);
            return Result.success("创建成功", id);
        } catch (com.platform.common.exception.BusinessException e) {
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("创建仓库失败, warehouseCode={}, error={}", dto.getWarehouseCode(), e.getMessage(), e);
            return Result.fail("创建仓库失败: " + e.getMessage());
        }
    }

    @Operation(summary = "更新仓库")
    @PutMapping
    public Result<Boolean> update(@RequestBody WarehouseDTO dto) {
        boolean success = warehouseService.updateWarehouse(dto);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除仓库")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "仓库ID") @PathVariable Long id) {
        boolean success = warehouseService.deleteWarehouse(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }

    @Operation(summary = "查询所有前置仓（含经纬度/服务半径，供路由引擎使用）")
    @GetMapping("/forward-list")
    public Result<List<Warehouse>> listForwardWarehouses() {
        List<Warehouse> result = warehouseService.listForwardWarehouses();
        return Result.success("查询成功", result);
    }

    @Operation(summary = "查询虚拟仓列表")
    @GetMapping("/virtual-list")
    public Result<List<WarehouseVO>> listVirtualWarehouses(
            @Parameter(description = "虚拟仓类型: PRESALE/CAMPAIGN/FESTIVAL/CHANNEL，不传查全部")
            @RequestParam(required = false) String virtualType) {
        List<WarehouseVO> result = warehouseService.listVirtualWarehouses(virtualType);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "按仓库分类查询")
    @GetMapping("/by-category")
    public Result<List<WarehouseVO>> listByCategory(
            @Parameter(description = "仓库分类: PHYSICAL/VIRTUAL/FORWARD/TRANSIT")
            @RequestParam(required = false) String category) {
        List<WarehouseVO> result = warehouseService.listByCategory(category);
        return Result.success("查询成功", result);
    }
}
