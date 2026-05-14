package com.platform.module.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.dto.CustomerDTO;
import com.platform.module.masterdata.entity.Customer;
import com.platform.module.masterdata.service.CustomerService;
import com.platform.module.masterdata.vo.CustomerVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 客户主数据管理控制器
 *
 * @author platform
 * @since 2026-01-02
 */
@Tag(name = "客户主数据管理")
@RestController
@RequestMapping("/masterdata/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "分页查询客户列表")
    @GetMapping("/page")
    public Result<IPage<CustomerVO>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "客户名称") @RequestParam(required = false) String customerName,
            @Parameter(description = "客户类型") @RequestParam(required = false) Integer customerType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status
    ) {
        Page<Customer> page = new Page<>(current, size);
        IPage<CustomerVO> result = customerService.pageList(page, customerName, customerType, status);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "查询客户详情")
    @GetMapping("/{id}")
    public Result<CustomerVO> getById(@Parameter(description = "客户ID") @PathVariable Long id) {
        CustomerVO vo = customerService.getDetailById(id);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "根据客户编码查询")
    @GetMapping("/code/{customerCode}")
    public Result<CustomerVO> getByCode(@Parameter(description = "客户编码") @PathVariable String customerCode) {
        CustomerVO vo = customerService.getByCustomerCode(customerCode);
        return Result.success("查询成功", vo);
    }

    @Operation(summary = "创建客户")
    @PostMapping
    public Result<Long> create(@RequestBody CustomerDTO dto) {
        Long id = customerService.createCustomer(dto);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "更新客户")
    @PutMapping
    public Result<Boolean> update(@RequestBody CustomerDTO dto) {
        boolean success = customerService.updateCustomer(dto);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "删除客户")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "客户ID") @PathVariable Long id) {
        boolean success = customerService.deleteCustomer(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }

    @Operation(summary = "批量删除客户")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDelete(@Parameter(description = "客户ID列表") @RequestBody java.util.List<Long> ids) {
        boolean success = customerService.removeBatchByIds(ids);
        return success ? Result.success("批量删除成功", true) : Result.fail("批量删除失败");
    }

    @Operation(summary = "批量修改客户状态")
    @PutMapping("/batch/status")
    public Result<Boolean> batchUpdateStatus(
            @Parameter(description = "客户ID列表") @RequestBody java.util.List<Long> ids,
            @Parameter(description = "状态 0-停用 1-启用") @RequestParam Integer status) {
        boolean success = customerService.batchUpdateStatus(ids, status);
        return success ? Result.success("批量修改状态成功", true) : Result.fail("批量修改状态失败");
    }

    @Operation(summary = "批量设置客户类型")
    @PutMapping("/batch/type")
    public Result<Boolean> batchUpdateType(
            @Parameter(description = "客户ID列表") @RequestBody java.util.List<Long> ids,
            @Parameter(description = "客户类型") @RequestParam Integer customerType) {
        boolean success = customerService.batchUpdateType(ids, customerType);
        return success ? Result.success("批量设置类型成功", true) : Result.fail("批量设置类型失败");
    }

    @Operation(summary = "按类型统计客户数量")
    @GetMapping("/statistics/type")
    public Result<java.util.Map<String, Long>> statisticsByType() {
        java.util.Map<String, Long> statistics = customerService.countByType();
        return Result.success(statistics);
    }

    @Operation(summary = "按状态统计客户数量")
    @GetMapping("/statistics/status")
    public Result<java.util.Map<String, Long>> statisticsByStatus() {
        java.util.Map<String, Long> statistics = customerService.countByStatus();
        return Result.success(statistics);
    }

    @Operation(summary = "按地区统计客户数量")
    @GetMapping("/statistics/region")
    public Result<java.util.Map<String, Long>> statisticsByRegion() {
        java.util.Map<String, Long> statistics = customerService.countByRegion();
        return Result.success(statistics);
    }

    @Operation(summary = "按信用额度区间查询客户")
    @GetMapping("/credit-limit")
    public Result<IPage<CustomerVO>> queryByCreditLimit(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "最低信用额度") @RequestParam(required = false) java.math.BigDecimal minCredit,
            @Parameter(description = "最高信用额度") @RequestParam(required = false) java.math.BigDecimal maxCredit) {
        Page<Customer> page = new Page<>(current, size);
        IPage<CustomerVO> result = customerService.queryByCreditLimit(page, minCredit, maxCredit);
        return Result.success(result);
    }

    @Operation(summary = "按地区查询客户")
    @GetMapping("/region")
    public Result<IPage<CustomerVO>> queryByRegion(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "省份") @RequestParam(required = false) String province,
            @Parameter(description = "城市") @RequestParam(required = false) String city) {
        Page<Customer> page = new Page<>(current, size);
        IPage<CustomerVO> result = customerService.queryByRegion(page, province, city);
        return Result.success(result);
    }

    @Operation(summary = "导出客户列表")
    @GetMapping("/export")
    public void exportCustomers(
            @Parameter(description = "客户名称") @RequestParam(required = false) String customerName,
            @Parameter(description = "客户类型") @RequestParam(required = false) Integer customerType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        customerService.exportCustomers(customerName, customerType, status, response);
    }

    @Operation(summary = "下载导入模板")
    @GetMapping("/template")
    public void downloadTemplate(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        customerService.downloadTemplate(response);
    }

    @Operation(summary = "批量导入客户")
    @PostMapping("/import")
    public Result<String> importCustomers(@Parameter(description = "Excel文件") @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        String message = customerService.importCustomers(file);
        return Result.success(message);
    }
}
