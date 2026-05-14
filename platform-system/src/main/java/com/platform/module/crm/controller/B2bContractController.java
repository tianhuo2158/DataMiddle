package com.platform.module.crm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.crm.entity.B2bContract;
import com.platform.module.crm.service.B2bContractService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * B2B合同管理控制器
 */
@Tag(name = "CRM-B2B合同管理")
@RestController
@RequestMapping("/crm/contract")
@RequiredArgsConstructor
public class B2bContractController {

    private final B2bContractService contractService;

    @Operation(summary = "分页查询合同列表")
    @GetMapping("/page")
    public Result<IPage<B2bContract>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "客户ID") @RequestParam(required = false) Long customerId,
            @Parameter(description = "状态 1草稿 2执行中 3已完成 4已到期 5已终止") @RequestParam(required = false) Integer status,
            @Parameter(description = "合同类型 1年度框架 2项目 3补充协议") @RequestParam(required = false) Integer contractType,
            @Parameter(description = "关键词(合同编号/名称/客户名称)") @RequestParam(required = false) String keyword) {
        Page<B2bContract> page = new Page<>(current, size);
        return Result.success("查询成功", contractService.pageList(page, customerId, status, contractType, keyword));
    }

    @Operation(summary = "查询合同详情")
    @GetMapping("/{id}")
    public Result<B2bContract> getById(@PathVariable Long id) {
        return Result.success("查询成功", contractService.getById(id));
    }

    @Operation(summary = "创建合同")
    @PostMapping
    public Result<Long> create(@RequestBody B2bContract contract) {
        Long id = contractService.createContract(contract);
        return Result.success("创建成功", id);
    }

    @Operation(summary = "更新合同")
    @PutMapping
    public Result<Boolean> update(@RequestBody B2bContract contract) {
        boolean success = contractService.updateContract(contract);
        return success ? Result.success("更新成功", true) : Result.fail("更新失败");
    }

    @Operation(summary = "终止合同")
    @PutMapping("/terminate/{id}")
    public Result<Boolean> terminate(
            @PathVariable Long id,
            @Parameter(description = "终止原因") @RequestParam(required = false) String reason) {
        boolean success = contractService.terminateContract(id, reason);
        return success ? Result.success("合同已终止", true) : Result.fail("操作失败");
    }

    @Operation(summary = "续签合同")
    @PostMapping("/renew/{id}")
    public Result<Long> renew(@PathVariable Long id) {
        Long newId = contractService.renewContract(id);
        return Result.success("续签成功，新合同ID", newId);
    }

    @Operation(summary = "更新合同履约进度")
    @PutMapping("/fulfill/{id}")
    public Result<Boolean> updateFulfillment(
            @PathVariable Long id,
            @Parameter(description = "本次履约金额") @RequestParam BigDecimal amount) {
        boolean success = contractService.updateFulfillment(id, amount);
        return success ? Result.success("履约进度已更新", true) : Result.fail("更新失败");
    }

    @Operation(summary = "查询即将到期合同")
    @GetMapping("/expiring")
    public Result<List<B2bContract>> queryExpiring(
            @Parameter(description = "距到期天数(默认30天)") @RequestParam(defaultValue = "30") int days) {
        return Result.success(contractService.queryExpiringContracts(days));
    }

    @Operation(summary = "删除合同(仅草稿状态)")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        B2bContract contract = contractService.getById(id);
        if (contract == null) {
            return Result.fail("合同不存在");
        }
        if (contract.getStatus() != 1) {
            return Result.fail("仅草稿状态的合同可以删除");
        }
        boolean success = contractService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.fail("删除失败");
    }
}
