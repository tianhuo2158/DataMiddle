package com.platform.module.crm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.crm.entity.CustomerVisit;
import com.platform.module.crm.service.CustomerVisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 客户拜访记录控制器
 */
@Tag(name = "CRM-客户拜访管理")
@RestController
@RequestMapping("/crm/visit")
@RequiredArgsConstructor
public class CustomerVisitController {

    private final CustomerVisitService visitService;

    @Operation(summary = "分页查询拜访记录")
    @GetMapping("/page")
    public Result<IPage<CustomerVisit>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "客户ID") @RequestParam(required = false) Long customerId,
            @Parameter(description = "拜访类型 1-上门 2-电话 3-线上 4-展会") @RequestParam(required = false) Integer visitType,
            @Parameter(description = "状态 1-计划中 2-已完成 3-已取消") @RequestParam(required = false) Integer status,
            @Parameter(description = "拜访人") @RequestParam(required = false) String visitor) {
        Page<CustomerVisit> page = new Page<>(current, size);
        return Result.success("查询成功", visitService.pageList(page, customerId, visitType, status, visitor));
    }

    @Operation(summary = "根据ID查询拜访详情")
    @GetMapping("/{id}")
    public Result<CustomerVisit> getById(@PathVariable Long id) {
        return Result.success("查询成功", visitService.getById(id));
    }

    @Operation(summary = "创建拜访计划")
    @PostMapping
    public Result<Long> create(@RequestBody CustomerVisit visit) {
        Long id = visitService.createVisit(visit);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "完成拜访(填写拜访记录)")
    @PutMapping("/complete")
    public Result<Boolean> complete(@RequestBody CustomerVisit visit) {
        boolean success = visitService.completeVisit(visit);
        return success ? Result.success("拜访记录已完成", true) : Result.fail("更新失败");
    }

    @Operation(summary = "取消拜访")
    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancel(
            @PathVariable Long id,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        boolean success = visitService.cancelVisit(id, reason);
        return success ? Result.success("已取消", true) : Result.fail("取消失败");
    }

    @Operation(summary = "删除拜访记录")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = visitService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }

    @Operation(summary = "统计某客户拜访次数")
    @GetMapping("/count/{customerId}")
    public Result<Long> countByCustomer(@PathVariable Long customerId) {
        return Result.success(visitService.countByCustomerId(customerId));
    }
}
