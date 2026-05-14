package com.platform.module.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.finance.dto.AccountReceivableQueryDTO;
import com.platform.module.finance.dto.CollectionRecordDTO;
import com.platform.module.finance.entity.AccountReceivable;
import com.platform.module.finance.service.AccountReceivableService;
import com.platform.module.finance.vo.AccountReceivableDetailVO;
import com.platform.module.finance.vo.ReceivableAgingVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 应收账款管理 Controller
 *
 * @author platform
 * @since 2026-03-29
 */
@Slf4j
@RestController
@RequestMapping("/finance/receivable")
@Tag(name = "应收账款管理", description = "应收账款台账、收款登记、账龄分析")
public class AccountReceivableController {

    @Autowired
    private AccountReceivableService accountReceivableService;

    @GetMapping("/page")
    @Operation(summary = "分页查询应收账款")
    public Result<IPage<AccountReceivable>> page(AccountReceivableQueryDTO query) {
        try {
            Page<AccountReceivable> page = new Page<>(query.getPageNum(), query.getPageSize());
            IPage<AccountReceivable> result = accountReceivableService.pageList(page, query);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("分页查询应收账款失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询应收账款详情")
    public Result<AccountReceivableDetailVO> detail(@PathVariable Long id) {
        try {
            AccountReceivableDetailVO detail = accountReceivableService.getDetail(id);
            return Result.success("查询成功", detail);
        } catch (Exception e) {
            log.error("查询应收账款详情失败, id={}", id, e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/collection")
    @Operation(summary = "登记收款")
    public Result<Void> collection(@RequestBody CollectionRecordDTO dto) {
        try {
            accountReceivableService.recordCollection(dto);
            return Result.success("收款登记成功", null);
        } catch (Exception e) {
            log.error("登记收款失败", e);
            return Result.fail("登记失败: " + e.getMessage());
        }
    }

    @PostMapping("/refresh-overdue")
    @Operation(summary = "刷新逾期状态")
    public Result<Integer> refreshOverdue() {
        try {
            int count = accountReceivableService.refreshOverdueStatus();
            return Result.success("刷新成功，更新" + count + "条", count);
        } catch (Exception e) {
            log.error("刷新逾期状态失败", e);
            return Result.fail("刷新失败: " + e.getMessage());
        }
    }

    @GetMapping("/aging-analysis")
    @Operation(summary = "应收账款账龄分析")
    public Result<Map<String, Object>> agingAnalysis(
            @RequestParam(required = false) Long legalEntityId) {
        try {
            ReceivableAgingVO aging = accountReceivableService.agingAnalysis(legalEntityId);
            Map<String, Object> result = new HashMap<>();
            if (aging != null) {
                double overdueAmt = (aging.getAmount61to90() != null ? aging.getAmount61to90().doubleValue() : 0)
                        + (aging.getAmountOver90() != null ? aging.getAmountOver90().doubleValue() : 0);
                result.put("totalOutstanding", aging.getTotalOutstanding());
                result.put("overdueAmount", overdueAmt);
                result.put("dueSoonCount", aging.getCount0to30() != null ? aging.getCount0to30() : 0);
                result.put("monthReceived", 0);
                result.put("agingDetails", aging);
            } else {
                result.put("totalOutstanding", 0);
                result.put("overdueAmount", 0);
                result.put("dueSoonCount", 0);
                result.put("monthReceived", 0);
            }
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("账龄分析失败", e);
            return Result.fail("账龄分析失败: " + e.getMessage());
        }
    }

    @PostMapping("/write-off/{id}")
    @Operation(summary = "核销应收账款")
    public Result<Void> writeOff(@PathVariable Long id, @RequestParam(required = false) String remark) {
        try {
            accountReceivableService.writeOff(id, remark);
            return Result.success("核销成功", null);
        } catch (Exception e) {
            log.error("核销应收账款失败, id={}", id, e);
            return Result.fail("核销失败: " + e.getMessage());
        }
    }

    @PostMapping("/cancel/{id}")
    @Operation(summary = "取消应收账款")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        try {
            accountReceivableService.cancel(id, reason);
            return Result.success("取消成功", null);
        } catch (Exception e) {
            log.error("取消应收账款失败, id={}", id, e);
            return Result.fail("取消失败: " + e.getMessage());
        }
    }

    @GetMapping("/reconcile")
    @Operation(summary = "客户对账单")
    public Result<List<AccountReceivable>> reconcile(
            @RequestParam Long customerId,
            @RequestParam(required = false) Long legalEntityId) {
        try {
            List<AccountReceivable> list = accountReceivableService.customerReconcile(customerId, legalEntityId);
            return Result.success("查询成功", list);
        } catch (Exception e) {
            log.error("客户对账查询失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }
}
