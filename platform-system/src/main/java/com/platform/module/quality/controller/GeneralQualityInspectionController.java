package com.platform.module.quality.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.quality.entity.QualityInspection;
import com.platform.module.quality.service.IQualityInspectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 质检单管理Controller
 */
@Tag(name = "通用质检管理", description = "质检单创建、执行、审核等功能")
@RestController
@RequestMapping("/quality/inspection")
@RequiredArgsConstructor
public class GeneralQualityInspectionController {

    private final IQualityInspectionService qualityInspectionService;

    /**
     * 创建质检单
     */
    @PostMapping("/create")
    @Operation(summary = "创建质检单", description = "根据批次、商品等信息创建质检单")
    public Result<QualityInspection> create(@RequestBody QualityInspection inspection) {
        QualityInspection result = qualityInspectionService.createInspection(inspection);
        return Result.success(result);
    }

    /**
     * 执行质检
     */
    @PostMapping("/execute/{inspectionId}")
    @Operation(summary = "执行质检", description = "填写质检项检验结果")
    public Result<Void> execute(
            @Parameter(description = "质检单ID") @PathVariable Long inspectionId,
            @Parameter(description = "质检项结果列表") @RequestBody java.util.List<com.platform.module.quality.entity.QualityInspectionItem> items
    ) {
        qualityInspectionService.executeInspection(inspectionId, items);
        return Result.success();
    }

    /**
     * 质检审核
     */
    @PostMapping("/audit/{inspectionId}")
    @Operation(summary = "质检审核", description = "审核质检结果")
    public Result<Void> audit(
            @Parameter(description = "质检单ID") @PathVariable Long inspectionId,
            @Parameter(description = "审核结果:1通过,2不通过") @RequestParam Integer auditResult,
            @Parameter(description = "审核人ID") @RequestParam Long auditorId,
            @Parameter(description = "审核人姓名") @RequestParam String auditorName,
            @Parameter(description = "审核备注") @RequestParam(required = false) String auditRemark
    ) {
        qualityInspectionService.auditInspection(inspectionId, auditResult, auditorId, auditorName, auditRemark);
        return Result.success();
    }

    /**
     * 分页查询质检单
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询质检单")
    public Result<IPage<QualityInspection>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "质检状态") @RequestParam(required = false) Integer inspectionStatus,
            @Parameter(description = "商品ID") @RequestParam(required = false) Long productId,
            @Parameter(description = "批次号") @RequestParam(required = false) String batchNo
    ) {
        Page<QualityInspection> page = new Page<>(pageNum, pageSize);
        IPage<QualityInspection> result = qualityInspectionService.lambdaQuery()
                .eq(inspectionStatus != null, QualityInspection::getInspectionStatus, inspectionStatus)
                .eq(productId != null, QualityInspection::getProductId, productId)
                .eq(batchNo != null && !batchNo.isEmpty(), QualityInspection::getBatchNo, batchNo)
                .orderByDesc(QualityInspection::getCreateTime)
                .page(page);
        return Result.success(result);
    }

    /**
     * 查询质检单详情
     */
    @GetMapping("/{inspectionId}")
    @Operation(summary = "查询质检单详情")
    public Result<QualityInspection> getById(
            @Parameter(description = "质检单ID") @PathVariable Long inspectionId
    ) {
        QualityInspection inspection = qualityInspectionService.getById(inspectionId);
        if (inspection == null) {
            return Result.error("质检单不存在");
        }
        return Result.success(inspection);
    }

    /**
     * 删除质检单
     */
    @DeleteMapping("/{inspectionId}")
    @Operation(summary = "删除质检单", description = "仅待质检状态可删除")
    public Result<Void> delete(
            @Parameter(description = "质检单ID") @PathVariable Long inspectionId
    ) {
        QualityInspection inspection = qualityInspectionService.getById(inspectionId);
        if (inspection == null) {
            return Result.error("质检单不存在");
        }
        if (inspection.getInspectionStatus() != 1) {
            return Result.error("只能删除待质检状态的质检单");
        }
        boolean success = qualityInspectionService.removeById(inspectionId);
        return success ? Result.success() : Result.error("删除失败");
    }
}
