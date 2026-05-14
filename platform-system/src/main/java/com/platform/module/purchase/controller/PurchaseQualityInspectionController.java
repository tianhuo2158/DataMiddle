package com.platform.module.purchase.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.quality.entity.QualityInspection;
import com.platform.module.purchase.service.QualityInspectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 质检管理Controller
 *
 * @author CodeBuddy
 * @date 2026-02-11
 */
@Slf4j
@RestController
@RequestMapping("/purchase/inspection")
@Tag(name = "采购质检管理", description = "采购入库质检管理相关接口")
public class PurchaseQualityInspectionController {

    @Resource
    private QualityInspectionService qualityInspectionService;

    /**
     * 创建质检单
     */
    @PostMapping("/create")
    @Operation(summary = "创建质检单", description = "基于收货单创建质检单")
    public Result<Long> createInspection(@RequestBody Map<String, Object> params) {
        try {
            Long receiptId = Long.valueOf(params.get("receiptId").toString());
            Long inspectionId = qualityInspectionService.createInspection(receiptId);
            
            Result<Long> result = Result.success();
            result.setMessage("质检单创建成功");
            result.setData(inspectionId);
            return result;
        } catch (Exception e) {
            log.error("创建质检单失败：{}", e.getMessage(), e);
            return Result.fail("创建质检单失败：" + e.getMessage());
        }
    }

    /**
     * 查询质检单列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询质检单列表", description = "分页查询质检单列表")
    public Result<IPage<QualityInspection>> queryList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        try {
            Page<QualityInspection> page = new Page<>(current, size);
            IPage<QualityInspection> result = qualityInspectionService.queryInspections(page, status);
            
            Result<IPage<QualityInspection>> res = Result.success();
            res.setMessage("查询成功");
            res.setData(result);
            return res;
        } catch (Exception e) {
            log.error("查询质检单列表失败：{}", e.getMessage(), e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    /**
     * 查询质检单详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询质检单详情", description = "根据ID查询质检单详情")
    public Result<QualityInspection> getDetail(@PathVariable Long id) {
        try {
            QualityInspection inspection = qualityInspectionService.getInspectionDetail(id);
            
            Result<QualityInspection> result = Result.success();
            result.setMessage("查询成功");
            result.setData(inspection);
            return result;
        } catch (Exception e) {
            log.error("查询质检单详情失败：{}", e.getMessage(), e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    /**
     * 质检通过
     */
    @PostMapping("/{id}/pass")
    @Operation(summary = "质检通过", description = "质检通过并自动生成入库单")
    public Result<Void> passInspection(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            String remarks = params.get("remarks") != null ? params.get("remarks").toString() : "";
            qualityInspectionService.passInspection(id, remarks);
            
            Result<Void> result = Result.success();
            result.setMessage("质检通过，入库单已自动生成");
            return result;
        } catch (Exception e) {
            log.error("质检通过操作失败：{}", e.getMessage(), e);
            return Result.fail("操作失败：" + e.getMessage());
        }
    }

    /**
     * 质检拒绝
     */
    @PostMapping("/{id}/reject")
    @Operation(summary = "质检拒绝", description = "质检不合格拒绝")
    public Result<Void> rejectInspection(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            String reason = params.get("reason") != null ? params.get("reason").toString() : "质检不合格";
            qualityInspectionService.rejectInspection(id, reason);
            
            Result<Void> result = Result.success();
            result.setMessage("质检拒绝成功");
            return result;
        } catch (Exception e) {
            log.error("质检拒绝操作失败：{}", e.getMessage(), e);
            return Result.fail("操作失败：" + e.getMessage());
        }
    }

    /**
     * 不合格品处理
     */
    @PostMapping("/{id}/handle-defective")
    @Operation(summary = "不合格品处理", description = "处理不合格品（1-退货 2-降价 3-报废）")
    public Result<Void> handleDefective(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            Integer handleType = Integer.valueOf(params.get("handleType").toString());
            String remarks = params.get("remarks") != null ? params.get("remarks").toString() : "";
            
            qualityInspectionService.handleDefective(id, handleType, remarks);
            
            Result<Void> result = Result.success();
            result.setMessage("不合格品处理成功");
            return result;
        } catch (Exception e) {
            log.error("不合格品处理失败：{}", e.getMessage(), e);
            return Result.fail("处理失败：" + e.getMessage());
        }
    }

    /**
     * 查询质检统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "质检统计", description = "查询质检统计数据")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            Map<String, Object> statistics = qualityInspectionService.getInspectionStatistics(
                    supplierId, startDate, endDate);
            
            Result<Map<String, Object>> result = Result.success();
            result.setMessage("查询成功");
            result.setData(statistics);
            return result;
        } catch (Exception e) {
            log.error("查询质检统计失败：{}", e.getMessage(), e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }
}
