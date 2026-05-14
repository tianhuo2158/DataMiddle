package com.platform.module.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.dto.SupplierDTO;
import com.platform.module.masterdata.entity.Supplier;
import com.platform.module.masterdata.service.SupplierService;
import com.platform.module.masterdata.vo.SupplierVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 供应商主数据管理控制器
 *
 * @author platform
 * @since 2026-01-02
 */
@Tag(name = "供应商主数据管理")
@RestController
@RequestMapping("/masterdata/supplier")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @Operation(summary = "分页查询供应商列表")
    @GetMapping("/page")
    public Result<IPage<SupplierVO>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "供应商名称") @RequestParam(required = false) String supplierName,
            @Parameter(description = "供应商类型") @RequestParam(required = false) Integer supplierType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status
    ) {
        Page<Supplier> page = new Page<>(current, size);
        IPage<SupplierVO> result = supplierService.pageList(page, supplierName, supplierType, status);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "查询供应商详情")
    @GetMapping("/{id}")
    public Result<SupplierVO> getById(@Parameter(description = "供应商ID") @PathVariable Long id) {
        SupplierVO vo = supplierService.getDetailById(id);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "根据供应商编码查询")
    @GetMapping("/code/{supplierCode}")
    public Result<SupplierVO> getByCode(@Parameter(description = "供应商编码") @PathVariable String supplierCode) {
        SupplierVO vo = supplierService.getBySupplierCode(supplierCode);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "创建供应商")
    @PostMapping
    public Result<Long> create(@RequestBody SupplierDTO dto) {
        Long id = supplierService.createSupplier(dto);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "更新供应商")
    @PutMapping
    public Result<Boolean> update(@RequestBody SupplierDTO dto) {
        boolean success = supplierService.updateSupplier(dto);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除供应商")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "供应商ID") @PathVariable Long id) {
        boolean success = supplierService.deleteSupplier(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }

    @Operation(summary = "批量删除供应商")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDelete(@Parameter(description = "供应商ID列表") @RequestBody java.util.List<Long> ids) {
        boolean success = supplierService.removeBatchByIds(ids);
        return success ? Result.success("批量删除成功", true) : Result.fail("批量删除失败");
    }

    @Operation(summary = "批量修改供应商状态")
    @PutMapping("/batch/status")
    public Result<Boolean> batchUpdateStatus(
            @Parameter(description = "供应商ID列表") @RequestBody java.util.List<Long> ids,
            @Parameter(description = "状态 0-停用 1-启用") @RequestParam Integer status) {
        boolean success = supplierService.batchUpdateStatus(ids, status);
        return success ? Result.success("批量修改状态成功", true) : Result.fail("批量修改状态失败");
    }

    @Operation(summary = "批量设置信用等级")
    @PutMapping("/batch/credit-rating")
    public Result<Boolean> batchUpdateCreditRating(
            @Parameter(description = "供应商ID列表") @RequestBody java.util.List<Long> ids,
            @Parameter(description = "信用等级") @RequestParam Integer creditRating) {
        boolean success = supplierService.batchUpdateCreditRating(ids, creditRating);
        return success ? Result.success("批量设置信用等级成功", true) : Result.fail("批量设置信用等级失败");
    }

    @Operation(summary = "按类型统计供应商数量")
    @GetMapping("/statistics/type")
    public Result<java.util.Map<String, Long>> statisticsByType() {
        java.util.Map<String, Long> statistics = supplierService.countByType();
        return Result.success(statistics);
    }

    @Operation(summary = "按状态统计供应商数量")
    @GetMapping("/statistics/status")
    public Result<java.util.Map<String, Long>> statisticsByStatus() {
        java.util.Map<String, Long> statistics = supplierService.countByStatus();
        return Result.success(statistics);
    }

    @Operation(summary = "按信用等级统计供应商数量")
    @GetMapping("/statistics/credit-rating")
    public Result<java.util.Map<String, Long>> statisticsByCreditRating() {
        java.util.Map<String, Long> statistics = supplierService.countByCreditRating();
        return Result.success(statistics);
    }

    @Operation(summary = "按信用等级查询供应商")
    @GetMapping("/credit-rating/{rating}")
    public Result<IPage<SupplierVO>> queryByCreditRating(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "信用等级") @PathVariable Integer rating) {
        Page<Supplier> page = new Page<>(current, size);
        IPage<SupplierVO> result = supplierService.queryByCreditRating(page, rating);
        return Result.success(result);
    }

    @Operation(summary = "按类型查询供应商")
    @GetMapping("/type/{type}")
    public Result<IPage<SupplierVO>> queryByType(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "供应商类型") @PathVariable Integer type) {
        Page<Supplier> page = new Page<>(current, size);
        IPage<SupplierVO> result = supplierService.queryByType(page, type);
        return Result.success(result);
    }

    @Operation(summary = "导出供应商列表")
    @GetMapping("/export")
    public void exportSuppliers(
            @Parameter(description = "供应商名称") @RequestParam(required = false) String supplierName,
            @Parameter(description = "供应商类型") @RequestParam(required = false) Integer supplierType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        supplierService.exportSuppliers(supplierName, supplierType, status, response);
    }

    @Operation(summary = "下载导入模板")
    @GetMapping("/template")
    public void downloadTemplate(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        supplierService.downloadTemplate(response);
    }

    @Operation(summary = "批量导入供应商")
    @PostMapping("/import")
    public Result<String> importSuppliers(@Parameter(description = "Excel文件") @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        String message = supplierService.importSuppliers(file);
        return Result.success(message);
    }
}
