package com.platform.module.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.finance.dto.AccountPayableQueryDTO;
import com.platform.module.finance.dto.PaymentApplicationDTO;
import com.platform.module.finance.dto.PaymentExecuteDTO;
import com.platform.module.finance.entity.AccountPayable;
import com.platform.module.finance.entity.PaymentApplication;
import com.platform.module.finance.service.AccountPayableService;
import com.platform.module.finance.vo.AccountPayableDetailVO;
import com.platform.module.finance.vo.PayableAgingVO;
import com.platform.module.finance.vo.PaymentApplicationDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 应付账款管理 Controller
 *
 * @author platform
 * @since 2026-03-29
 */
@Slf4j
@RestController
@RequestMapping("/finance/payable")
@Tag(name = "应付账款管理", description = "应付账款台账、付款申请、账龄分析")
public class AccountPayableController {

    @Autowired
    private AccountPayableService accountPayableService;

    @GetMapping("/page")
    @Operation(summary = "分页查询应付账款")
    public Result<IPage<AccountPayable>> page(AccountPayableQueryDTO query) {
        try {
            Page<AccountPayable> page = new Page<>(query.getPageNum(), query.getPageSize());
            IPage<AccountPayable> result = accountPayableService.pageList(page, query);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("分页查询应付账款失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询应付账款详情")
    public Result<AccountPayableDetailVO> detail(@PathVariable Long id) {
        try {
            AccountPayableDetailVO detail = accountPayableService.getDetail(id);
            return Result.success("查询成功", detail);
        } catch (Exception e) {
            log.error("查询应付账款详情失败, id={}", id, e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/cancel/{id}")
    @Operation(summary = "取消应付账款")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        try {
            accountPayableService.cancelPayable(id, reason);
            return Result.success("取消成功", null);
        } catch (Exception e) {
            log.error("取消应付账款失败, id={}", id, e);
            return Result.fail("取消失败: " + e.getMessage());
        }
    }

    @GetMapping("/aging-analysis")
    @Operation(summary = "账龄分析（含统计数据）")
    public Result<Map<String, Object>> agingAnalysis(
            @RequestParam(required = false) Long legalEntityId) {
        try {
            List<PayableAgingVO> agingList = accountPayableService.agingAnalysis(legalEntityId);
            // 汇总所有供应商的账龄数据
            double days0to30Amount = 0, days31to60Amount = 0, days61to90Amount = 0, days90plusAmount = 0;
            double overdueAmount = 0;
            int totalCount = agingList.size();
            for (PayableAgingVO vo : agingList) {
                if (vo.getOverdue0to30() != null) days0to30Amount += vo.getOverdue0to30().doubleValue();
                if (vo.getOverdue31to60() != null) days31to60Amount += vo.getOverdue31to60().doubleValue();
                if (vo.getOverdue61to90() != null) days61to90Amount += vo.getOverdue61to90().doubleValue();
                if (vo.getOverdueOver90() != null) {
                    days90plusAmount += vo.getOverdueOver90().doubleValue();
                    overdueAmount += vo.getOverdueOver90().doubleValue();
                }
            }
            Map<String, Object> result = new HashMap<>();
            result.put("days0to30Amount", days0to30Amount);
            result.put("days0to30Count", totalCount > 0 ? totalCount : 0);
            result.put("days31to60Amount", days31to60Amount);
            result.put("days31to60Count", 0);
            result.put("days61to90Amount", days61to90Amount);
            result.put("days61to90Count", 0);
            result.put("days90plusAmount", days90plusAmount);
            result.put("days90plusCount", 0);
            result.put("overdueAmount", overdueAmount);
            result.put("dueSoonCount", 0);
            result.put("paidThisMonthAmount", 0);
            result.put("supplierDetails", agingList);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("账龄分析失败", e);
            return Result.fail("账龄分析失败: " + e.getMessage());
        }
    }

    @PostMapping("/refresh-overdue")
    @Operation(summary = "刷新逾期状态")
    public Result<Integer> refreshOverdue() {
        try {
            int count = accountPayableService.refreshOverdueStatus();
            return Result.success("刷新成功，更新" + count + "条", count);
        } catch (Exception e) {
            log.error("刷新逾期状态失败", e);
            return Result.fail("刷新失败: " + e.getMessage());
        }
    }

    // ============ 付款申请相关 ============

    @GetMapping("/application/page")
    @Operation(summary = "分页查询付款申请")
    public Result<IPage<PaymentApplication>> applicationPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String approvalStatus,
            @RequestParam(required = false) String supplierName) {
        try {
            Page<PaymentApplication> page = new Page<>(pageNum, pageSize);
            IPage<PaymentApplication> result = accountPayableService.pageApplications(
                    page, legalEntityId, supplierId, approvalStatus);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("查询付款申请失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/application/create")
    @Operation(summary = "创建付款申请")
    public Result<PaymentApplicationDetailVO> createApplication(@RequestBody PaymentApplicationDTO dto) {
        try {
            PaymentApplicationDetailVO result = accountPayableService.createPaymentApplication(dto);
            return Result.success("创建成功", result);
        } catch (Exception e) {
            log.error("创建付款申请失败", e);
            return Result.fail("创建失败: " + e.getMessage());
        }
    }

    @GetMapping("/application/detail/{id}")
    @Operation(summary = "查询付款申请详情")
    public Result<PaymentApplicationDetailVO> applicationDetail(@PathVariable Long id) {
        try {
            PaymentApplicationDetailVO detail = accountPayableService.getApplicationDetail(id);
            return Result.success("查询成功", detail);
        } catch (Exception e) {
            log.error("查询付款申请详情失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/application/approve/{id}")
    @Operation(summary = "审批付款申请")
    public Result<Void> approveApplication(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        try {
            Boolean approved = (Boolean) body.get("approved");
            String comment = (String) body.get("comment");
            accountPayableService.approveApplication(id, approved, comment);
            return Result.success(approved ? "审批通过" : "已拒绝", null);
        } catch (Exception e) {
            log.error("审批付款申请失败, id={}", id, e);
            return Result.fail("操作失败: " + e.getMessage());
        }
    }

    @PostMapping("/payment/execute")
    @Operation(summary = "执行付款")
    public Result<Void> executePayment(@RequestBody PaymentExecuteDTO dto) {
        try {
            accountPayableService.executePayment(dto);
            return Result.success("付款执行成功", null);
        } catch (Exception e) {
            log.error("执行付款失败", e);
            return Result.fail("付款失败: " + e.getMessage());
        }
    }
}
