package com.platform.module.production.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.production.dto.WorkReportRequest;
import com.platform.module.production.entity.WorkReport;
import com.platform.module.production.service.WorkReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工序报工管理Controller
 *
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Tag(name = "工序报工管理", description = "生产工序报工、工时统计等功能")
@RestController
@RequestMapping("/production/work-report")
public class WorkReportController {

    @Autowired
    private WorkReportService reportService;

    @Operation(summary = "创建工序报工")
    @PostMapping("/create")
    public Result<Long> createReport(@Valid @RequestBody WorkReportRequest request) {
        try {
            Long id = reportService.createReport(request);
            return Result.success(id);
        } catch (Exception e) {
            log.error("创建工序报工失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "查询报工单详情")
    @GetMapping("/{id}")
    public Result<WorkReport> getReportById(@Parameter(description = "报工单ID") @PathVariable Long id) {
        try {
            WorkReport report = reportService.getReportById(id);
            return Result.success(report);
        } catch (Exception e) {
            log.error("查询报工单详情失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "分页查询报工单列表")
    @GetMapping("/page")
    public Result<IPage<WorkReport>> listReports(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String orderNo) {
        try {
            IPage<WorkReport> page = reportService.listReports(current, size, orderNo);
            return Result.success(page);
        } catch (Exception e) {
            log.error("查询报工单列表失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "查询工单的所有报工记录")
    @GetMapping("/by-order/{orderId}")
    public Result<List<WorkReport>> listByOrderId(@PathVariable Long orderId) {
        try {
            List<WorkReport> reports = reportService.listByOrderId(orderId);
            return Result.success(reports);
        } catch (Exception e) {
            log.error("查询工单报工记录失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "查询工单报工汇总", description = "汇总某工单的总报工数量、合格数量、工时、良品率")
    @GetMapping("/summary/{orderId}")
    public Result<Map<String, Object>> getOrderReportSummary(@PathVariable Long orderId) {
        try {
            List<WorkReport> reports = reportService.listByOrderId(orderId);
            Map<String, Object> summary = new HashMap<>();
            BigDecimal totalReportQty = BigDecimal.ZERO;
            BigDecimal totalQualifiedQty = BigDecimal.ZERO;
            BigDecimal totalUnqualifiedQty = BigDecimal.ZERO;
            BigDecimal totalWorkHours = BigDecimal.ZERO;
            int reportCount = reports.size();

            for (WorkReport r : reports) {
                if (r.getReportQty() != null) totalReportQty = totalReportQty.add(r.getReportQty());
                if (r.getQualifiedQty() != null) totalQualifiedQty = totalQualifiedQty.add(r.getQualifiedQty());
                if (r.getUnqualifiedQty() != null) totalUnqualifiedQty = totalUnqualifiedQty.add(r.getUnqualifiedQty());
                if (r.getWorkHours() != null) totalWorkHours = totalWorkHours.add(r.getWorkHours());
            }

            BigDecimal qualifiedRate = totalReportQty.compareTo(BigDecimal.ZERO) > 0
                    ? totalQualifiedQty.divide(totalReportQty, 4, BigDecimal.ROUND_HALF_UP)
                            .multiply(new BigDecimal("100")).setScale(2, BigDecimal.ROUND_HALF_UP)
                    : BigDecimal.ZERO;

            summary.put("orderId", orderId);
            summary.put("reportCount", reportCount);
            summary.put("totalReportQty", totalReportQty);
            summary.put("totalQualifiedQty", totalQualifiedQty);
            summary.put("totalUnqualifiedQty", totalUnqualifiedQty);
            summary.put("totalWorkHours", totalWorkHours);
            summary.put("qualifiedRate", qualifiedRate);
            summary.put("reports", reports);
            return Result.success(summary);
        } catch (Exception e) {
            log.error("查询工单报工汇总失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
