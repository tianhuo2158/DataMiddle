package com.platform.module.mall.controller;

import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallMemberSign;
import com.platform.module.mall.service.IMallMemberSignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Member Sign-in Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/sign")
@RequiredArgsConstructor
@Tag(name = "Member Sign-in", description = "Daily sign-in and rewards")
public class MallMemberSignController {

    private final IMallMemberSignService signService;

    /**
     * Sign in today
     */
    @Operation(summary = "Sign in today", description = "Member daily sign-in")
    @PostMapping("/today")
    public Result<Map<String, Object>> signToday(
            @Parameter(description = "Member ID", required = true) @RequestAttribute Long userId) {
        
        log.info("Member sign-in: memberId={}", userId);
        
        Map<String, Object> result = signService.signIn(userId);
        
        Boolean success = (Boolean) result.get("success");
        if (Boolean.TRUE.equals(success)) {
            return Result.success((String) result.get("message"), result);
        } else {
            return Result.error((String) result.get("message"));
        }
    }

    /**
     * Check if signed today
     */
    @Operation(summary = "Check if signed today", description = "Check if member has signed in today")
    @GetMapping("/has-signed")
    public Result<Map<String, Object>> hasSignedToday(
            @Parameter(description = "Member ID", required = true) @RequestAttribute Long userId) {
        
        log.info("Check sign-in status: memberId={}", userId);
        
        boolean hasSigned = signService.hasSignedToday(userId);
        int continuousDays = signService.getContinuousDays(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("hasSigned", hasSigned);
        result.put("continuousDays", continuousDays);
        
        return Result.success("Query successful", result);
    }

    /**
     * Get sign-in calendar
     * 支持两种传参方式：
     * 1. yearMonth=2026-04（小程序端调用方式）
     * 2. year=2026&month=4（管理端调用方式）
     */
    @Operation(summary = "Get sign-in calendar", description = "Query member's sign-in records for a month")
    @GetMapping("/calendar")
    public Result<Map<String, Object>> getCalendar(
            @Parameter(description = "Member ID", required = true) @RequestAttribute Long userId,
            @Parameter(description = "Year-Month (yyyy-MM)") @RequestParam(required = false) String yearMonth,
            @Parameter(description = "Year") @RequestParam(required = false) Integer year,
            @Parameter(description = "Month") @RequestParam(required = false) Integer month) {
        
        // Default to current month
        YearMonth ym;
        if (yearMonth != null && yearMonth.contains("-")) {
            // 小程序端：yearMonth=2026-04
            try {
                ym = YearMonth.parse(yearMonth);
            } catch (Exception e) {
                ym = YearMonth.now();
            }
        } else if (year != null && month != null) {
            ym = YearMonth.of(year, month);
        } else {
            ym = YearMonth.now();
        }
        
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        
        log.info("Query sign-in calendar: memberId={}, year={}, month={}", userId, ym.getYear(), ym.getMonthValue());
        
        List<MallMemberSign> records = signService.getSignRecords(userId, startDate, endDate);
        int totalDays = signService.getMonthSignDays(userId, ym.getYear(), ym.getMonthValue());
        
        Map<String, Object> result = new HashMap<>();
        result.put("year", ym.getYear());
        result.put("month", ym.getMonthValue());
        result.put("totalDays", totalDays);
        result.put("records", records);
        
        return Result.success("Query successful", result);
    }

    /**
     * Get continuous sign-in days
     */
    @Operation(summary = "Get continuous sign-in days", description = "Query member's continuous sign-in days")
    @GetMapping("/continuous-days")
    public Result<Map<String, Object>> getContinuousDays(
            @Parameter(description = "Member ID", required = true) @RequestAttribute Long userId) {
        
        log.info("Query continuous sign-in days: memberId={}", userId);
        
        int continuousDays = signService.getContinuousDays(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("memberId", userId);
        result.put("continuousDays", continuousDays);
        
        return Result.success("Query successful", result);
    }
}
