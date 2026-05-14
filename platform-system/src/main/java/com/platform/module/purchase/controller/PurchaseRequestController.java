package com.platform.module.purchase.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.purchase.dto.ApproveRequestDTO;
import com.platform.module.purchase.dto.PurchaseRequestDTO;
import com.platform.module.purchase.entity.PurchaseRequest;
import com.platform.module.purchase.service.PurchaseRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 采购申请单Controller
 */
@Slf4j
@RestController
@RequestMapping("/purchase/request")
@Tag(name = "采购申请管理", description = "采购申请单的CRUD和审批操作")
public class PurchaseRequestController {
    
    @Resource
    private PurchaseRequestService purchaseRequestService;
    
    /**
     * 创建采购申请单
     */
    @PostMapping("/create")
    @Operation(summary = "创建采购申请单")
    public Result<PurchaseRequest> createRequest(@RequestBody PurchaseRequestDTO dto) {
        try {
            PurchaseRequest request = purchaseRequestService.createRequest(dto);
            return Result.success(request);
        } catch (Exception e) {
            log.error("创建采购申请单失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新采购申请单
     */
    @PutMapping("/update")
    @Operation(summary = "更新采购申请单")
    public Result<PurchaseRequest> updateRequest(@RequestBody PurchaseRequestDTO dto) {
        try {
            PurchaseRequest request = purchaseRequestService.updateRequest(dto);
            return Result.success(request);
        } catch (Exception e) {
            log.error("更新采购申请单失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除采购申请单
     */
    @DeleteMapping("/delete/{requestId}")
    @Operation(summary = "删除采购申请单")
    public Result<Void> deleteRequest(@PathVariable Long requestId) {
        try {
            purchaseRequestService.deleteRequest(requestId);
            return Result.success();
        } catch (Exception e) {
            log.error("删除采购申请单失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询采购申请单详情
     */
    @GetMapping("/detail/{requestId}")
    @Operation(summary = "查询采购申请单详情")
    public Result<PurchaseRequestDTO> getRequestDetail(@PathVariable Long requestId) {
        try {
            PurchaseRequestDTO dto = purchaseRequestService.getRequestDetail(requestId);
            return Result.success(dto);
        } catch (Exception e) {
            log.error("查询采购申请单详情失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 分页查询采购申请单列表
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询采购申请单列表")
    public Result<Page<PurchaseRequest>> listRequests(
            @RequestParam(required = false) Integer requestStatus,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<PurchaseRequest> page = purchaseRequestService.listRequests(requestStatus, pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            log.error("查询采购申请单列表失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 审批采购申请单
     */
    @PostMapping("/approve")
    @Operation(summary = "审批采购申请单")
    public Result<Void> approveRequest(@RequestBody ApproveRequestDTO dto) {
        try {
            purchaseRequestService.approveRequest(dto);
            return Result.success();
        } catch (Exception e) {
            log.error("审批采购申请单失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 取消采购申请单
     */
    @PostMapping("/cancel/{requestId}")
    @Operation(summary = "取消采购申请单")
    public Result<Void> cancelRequest(@PathVariable Long requestId) {
        try {
            purchaseRequestService.cancelRequest(requestId);
            return Result.success();
        } catch (Exception e) {
            log.error("取消采购申请单失败", e);
            return Result.error(e.getMessage());
        }
    }
}
