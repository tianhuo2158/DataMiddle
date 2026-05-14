package com.platform.module.purchase.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.purchase.dto.RequisitionApprovalDTO;
import com.platform.module.purchase.dto.RequisitionCreateDTO;
import com.platform.module.purchase.entity.PurchaseRequisition;
import com.platform.module.purchase.service.PurchaseRequisitionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 采购申请Controller
 *
 * @author Platform
 * @date 2026-02-05
 */
@Slf4j
@RestController
@RequestMapping("/purchase/requisition")
@RequiredArgsConstructor
@Tag(name = "采购申请管理", description = "采购申请创建、审批、查询等功能")
public class PurchaseRequisitionController {

    private final PurchaseRequisitionService requisitionService;

    @PostMapping("/create")
    @Operation(summary = "创建采购申请", description = "创建新的采购申请单")
    public Result<Long> createRequisition(@Validated @RequestBody RequisitionCreateDTO createDTO) {
        log.info("创建采购申请，申请人: {}, 物料数: {}", createDTO.getApplicant(), createDTO.getItems().size());
        Long requisitionId = requisitionService.createRequisition(createDTO);
        return Result.success(requisitionId);
    }

    @GetMapping("/list")
    @Operation(summary = "查询采购申请列表", description = "分页查询采购申请列表")
    public Result<Page<PurchaseRequisition>> listRequisitions(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "申请人") @RequestParam(required = false) String applicant) {
        log.info("查询采购申请列表，页码: {}, 每页数量: {}, 状态: {}", page, pageSize, status);
        Page<PurchaseRequisition> pageObj = new Page<>(page, pageSize);
        Page<PurchaseRequisition> result = requisitionService.pageRequisitions(pageObj, status, applicant);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询采购申请详情", description = "根据ID查询采购申请详情")
    public Result<PurchaseRequisition> getRequisitionDetail(
            @Parameter(description = "申请单ID") @PathVariable Long id) {
        log.info("查询采购申请详情，ID: {}", id);
        PurchaseRequisition requisition = requisitionService.getRequisitionWithItems(id);
        return Result.success(requisition);
    }

    @PostMapping("/submit")
    @Operation(summary = "提交审批", description = "提交采购申请进入审批流程")
    public Result<Boolean> submitForApproval(
            @Parameter(description = "申请单ID") @RequestParam Long requisitionId) {
        log.info("提交采购申请审批，ID: {}", requisitionId);
        boolean success = requisitionService.submitForApproval(requisitionId);
        return Result.success(success);
    }

    @PostMapping("/approve")
    @Operation(summary = "审批通过", description = "审批人审批通过采购申请")
    public Result<Boolean> approveRequisition(@Validated @RequestBody RequisitionApprovalDTO approvalDTO) {
        log.info("审批采购申请，申请单ID: {}, 审批状态: {}", approvalDTO.getRequisitionId(), approvalDTO.getApprovalStatus());
        boolean success = requisitionService.approveRequisition(approvalDTO);
        return Result.success(success);
    }

    @PostMapping("/reject")
    @Operation(summary = "审批拒绝", description = "审批人拒绝采购申请")
    public Result<Boolean> rejectRequisition(@Validated @RequestBody RequisitionApprovalDTO approvalDTO) {
        log.info("拒绝采购申请，申请单ID: {}", approvalDTO.getRequisitionId());
        boolean success = requisitionService.rejectRequisition(approvalDTO);
        return Result.success(success);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除采购申请", description = "删除草稿状态的采购申请")
    public Result<Boolean> deleteRequisition(
            @Parameter(description = "申请单ID") @PathVariable Long id) {
        log.info("删除采购申请，ID: {}", id);
        boolean success = requisitionService.removeById(id);
        return Result.success(success);
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消采购申请", description = "取消采购申请")
    public Result<Boolean> cancelRequisition(
            @Parameter(description = "申请单ID") @RequestParam Long requisitionId) {
        log.info("取消采购申请，ID: {}", requisitionId);
        boolean success = requisitionService.cancelRequisition(requisitionId);
        return Result.success(success);
    }
}
