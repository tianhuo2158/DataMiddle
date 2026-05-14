package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallMemberPointsLog;
import com.platform.module.mall.service.IMallMemberPointsLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Member Points Log Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/points-log")
@RequiredArgsConstructor
@Tag(name = "Member Points Log", description = "Points log query and management")
public class MallMemberPointsLogController {

    private final IMallMemberPointsLogService pointsLogService;

    /**
     * Get my points log
     */
    @Operation(summary = "Get my points log", description = "Query current member's points change records")
    @GetMapping("/my-list")
    public Result<Page<MallMemberPointsLog>> myList(
            @Parameter(description = "Member ID", required = true) @RequestAttribute Long userId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer pageSize) {
        
        log.info("Query member points log: memberId={}, pageNum={}, pageSize={}", userId, pageNum, pageSize);
        
        Page<MallMemberPointsLog> page = pointsLogService.getByMemberId(userId, pageNum, pageSize);
        return Result.success("Query successful", page);
    }

    /**
     * Get total points
     */
    @Operation(summary = "Get total points", description = "Query member's total accumulated points")
    @GetMapping("/total/{memberId}")
    public Result<Map<String, Object>> getTotal(
            @Parameter(description = "Member ID", required = true)
            @PathVariable Long memberId) {
        
        log.info("Query member total points: memberId={}", memberId);
        
        Integer total = pointsLogService.getTotalPointsByMember(memberId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("memberId", memberId);
        result.put("totalPoints", total);
        
        return Result.success("Query successful", result);
    }

    /**
     * Manual adjustment (Admin)
     */
    @Operation(summary = "Manual adjustment", description = "Admin manually adjusts member points")
    @PostMapping("/manual-adjust")
    public Result<Void> manualAdjust(
            @Parameter(description = "Member ID", required = true) @RequestParam Long memberId,
            @Parameter(description = "Points change (positive=add, negative=deduct)", required = true) @RequestParam Integer pointsChange,
            @Parameter(description = "Operator ID", required = true) @RequestParam Long operatorId,
            @Parameter(description = "Operator name", required = true) @RequestParam String operatorName,
            @Parameter(description = "Reason", required = true) @RequestParam String reason) {
        
        log.info("Manual adjust points: memberId={}, pointsChange={}, operator={}", memberId, pointsChange, operatorName);
        
        boolean success = pointsLogService.manualAdjust(memberId, pointsChange, operatorId, operatorName, reason);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Adjustment successful");
            return result;
        } else {
            return Result.fail("Adjustment failed");
        }
    }
}
