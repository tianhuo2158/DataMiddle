package com.platform.module.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.finance.dto.TransactionFlowQueryDTO;
import com.platform.module.finance.entity.TransactionFlow;
import com.platform.module.finance.service.TransactionFlowService;
import com.platform.module.finance.vo.TransactionFlowVO;
import com.platform.module.finance.vo.TransactionSummaryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统一交易流水 Controller
 *
 * @author platform
 * @since 2026-03-29
 */
@Slf4j
@RestController
@RequestMapping("/finance/transaction")
@Tag(name = "统一交易流水", description = "跨渠道交易流水查询与分析")
public class TransactionFlowController {

    @Autowired
    private TransactionFlowService transactionFlowService;

    @GetMapping("/page")
    @Operation(summary = "分页查询交易流水")
    public Result<IPage<TransactionFlowVO>> page(TransactionFlowQueryDTO dto) {
        try {
            IPage<TransactionFlowVO> result = transactionFlowService.pageQuery(dto);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("查询交易流水失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/summary")
    @Operation(summary = "获取汇总统计（今日/本月/待支付/已退款）")
    public Result<TransactionSummaryVO> summary() {
        try {
            TransactionSummaryVO summary = transactionFlowService.getSummaryStats();
            return Result.success("查询成功", summary);
        } catch (Exception e) {
            log.error("查询交易汇总失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/channel-distribution")
    @Operation(summary = "渠道分布分析")
    public Result<List<Map<String, Object>>> channelDistribution(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            List<Map<String, Object>> result = transactionFlowService.getChannelDistribution(startTime, endTime);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("渠道分布分析失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/source-distribution")
    @Operation(summary = "来源类型分布分析")
    public Result<List<Map<String, Object>>> sourceDistribution(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            List<Map<String, Object>> result = transactionFlowService.getSourceTypeDistribution(startTime, endTime);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("来源分布分析失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/daily-trend")
    @Operation(summary = "近N天每日趋势")
    public Result<List<Map<String, Object>>> dailyTrend(
            @RequestParam(defaultValue = "30") Integer days) {
        try {
            List<Map<String, Object>> result = transactionFlowService.getDailyTrend(days);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("每日趋势查询失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取流水详情")
    public Result<TransactionFlow> detail(@PathVariable Long id) {
        try {
            TransactionFlow flow = transactionFlowService.getFlowDetail(id);
            return Result.success("查询成功", flow);
        } catch (Exception e) {
            log.error("查询流水详情失败, id={}", id, e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }
}
