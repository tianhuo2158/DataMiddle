package com.platform.module.scheduler.controller;

import com.platform.common.result.Result;
import com.platform.module.scheduler.dto.MemberPushRequest;
import com.platform.module.scheduler.service.MemberPushService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 会员数据推送接口 - 数据调度层
 * 供CRM/营销自动化/BI系统拉取会员数据
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@RestController
@RequestMapping("/scheduler/member-push")
@RequiredArgsConstructor
@Tag(name = "数据调度-会员推送", description = "会员数据推送接口（供CRM/营销系统使用）")
public class MemberPushController {
    
    private final MemberPushService memberPushService;
    
    /**
     * 推送会员基础信息到CRM
     */
    @Operation(summary = "推送会员信息", description = "推送会员基础信息到CRM系统")
    @PostMapping("/info")
    public Result<Void> pushMemberInfo(@RequestParam Long customerId) {
        log.info("推送会员信息: customerId={}", customerId);
        
        memberPushService.pushMemberInfo(customerId);
        
        return Result.success();
    }
    
    /**
     * 推送会员订单数据到CRM（用于RFM分析）
     */
    @Operation(summary = "推送会员订单数据", description = "推送会员订单数据到CRM系统（用于RFM分析）")
    @PostMapping("/order")
    public Result<Void> pushMemberOrder(@RequestParam Long customerId) {
        log.info("推送会员订单数据: customerId={}", customerId);
        
        memberPushService.pushMemberOrderData(customerId);
        
        return Result.success();
    }
    
    /**
     * 推送会员积分变动到CRM
     */
    @Operation(summary = "推送积分变动", description = "推送会员积分变动数据")
    @PostMapping("/points")
    public Result<Void> pushMemberPoints(@RequestParam Long customerId, @RequestParam Integer points, @RequestParam String reason) {
        log.info("推送会员积分变动: customerId={}, points={}, reason={}", customerId, points, reason);
        
        memberPushService.pushMemberPoints(customerId, points, reason);
        
        return Result.success();
    }
    
    /**
     * 推送会员等级变更到CRM
     */
    @Operation(summary = "推送等级变更", description = "推送会员等级变更")
    @PostMapping("/level")
    public Result<Void> pushMemberLevel(@RequestParam Long customerId, @RequestParam String oldLevel, @RequestParam String newLevel) {
        log.info("推送会员等级变更: customerId={}, level={}->{}", customerId, oldLevel, newLevel);
        
        memberPushService.pushMemberLevel(customerId, oldLevel, newLevel);
        
        return Result.success();
    }
    
    /**
     * 批量推送会员RFM分析数据到BI系统
     */
    @Operation(summary = "批量推送RFM数据", description = "批量推送会员RFM分析数据到BI系统")
    @PostMapping("/rfm/batch")
    public Result<Void> pushRfmBatch() {
        log.info("批量推送会员RFM数据");
        
        memberPushService.pushRfmDataBatch();
        
        return Result.success();
    }
}
