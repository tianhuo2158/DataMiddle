package com.platform.module.distributor.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.distributor.entity.DistAccountReceivable;
import com.platform.module.distributor.entity.DistPaymentRecord;
import com.platform.module.distributor.service.IDistReceivableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 应收账款Controller
 */
@Slf4j
@RestController
@RequestMapping("/distributor/receivable")
@RequiredArgsConstructor
@Tag(name = "B端分销系统-应收账款", description = "应收账款查询、收款登记、对账单、逾期管理")
public class DistReceivableController {

    private final IDistReceivableService receivableService;

    @Operation(summary = "分页查询应收账款")
    @GetMapping("/page")
    public Result<IPage<DistAccountReceivable>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "分销商ID") @RequestParam(required = false) Long distributorId,
            @Parameter(description = "状态:1-未收款 2-部分收款 3-已收款 4-逾期") @RequestParam(required = false) Integer status,
            @Parameter(description = "到期日开始 yyyy-MM-dd") @RequestParam(required = false) String startDate,
            @Parameter(description = "到期日结束 yyyy-MM-dd") @RequestParam(required = false) String endDate) {
        return Result.success("查询成功",
                receivableService.page(pageNum, pageSize, distributorId, status, startDate, endDate));
    }

    @Operation(summary = "查询逾期应收账款")
    @GetMapping("/overdue")
    public Result<List<DistAccountReceivable>> overdue() {
        return Result.success("查询成功", receivableService.listOverdue());
    }

    @Operation(summary = "收款登记（核销应收账款）")
    @PostMapping("/payment")
    public Result<Void> recordPayment(@RequestBody Map<String, Object> body) {
        try {
            DistPaymentRecord payment = new DistPaymentRecord();
            payment.setDistributorId(body.get("distributorId") != null ?
                    Long.valueOf(body.get("distributorId").toString()) : null);
            payment.setDistributorCode((String) body.get("distributorCode"));
            payment.setDistributorName((String) body.get("distributorName"));
            payment.setPaymentAmount(new java.math.BigDecimal(body.get("paymentAmount").toString()));
            payment.setPaymentMethod(body.get("paymentMethod") != null ?
                    (Integer) body.get("paymentMethod") : 1);
            payment.setBankName((String) body.get("bankName"));
            payment.setTransactionNo((String) body.get("transactionNo"));
            payment.setRemark((String) body.get("remark"));
            payment.setCreateBy((String) body.getOrDefault("createBy", "admin"));

            @SuppressWarnings("unchecked")
            List<Integer> ids = (List<Integer>) body.get("receivableIds");
            List<Long> receivableIds = null;
            if (ids != null) {
                receivableIds = ids.stream().map(Long::valueOf).collect(java.util.stream.Collectors.toList());
            }
            receivableService.recordPayment(payment, receivableIds);
            Result<Void> r = Result.success(); r.setMessage("收款登记成功"); return r;
        } catch (Exception e) {
            log.error("Record payment error: {}", e.getMessage(), e);
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "查询对账单（指定分销商+月份）")
    @GetMapping("/statement")
    public Result<Map<String, Object>> statement(
            @Parameter(description = "分销商ID") @RequestParam Long distributorId,
            @Parameter(description = "年月 yyyy-MM") @RequestParam String yearMonth) {
        return Result.success("查询成功", receivableService.statement(distributorId, yearMonth));
    }

    @Operation(summary = "刷新逾期状态（手动触发）")
    @PostMapping("/refresh-overdue")
    public Result<Void> refreshOverdue() {
        receivableService.refreshOverdueStatus();
        Result<Void> r = Result.success(); r.setMessage("逾期状态刷新完成"); return r;
    }
}
