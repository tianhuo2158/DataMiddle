package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MemberBehaviorLog;
import com.platform.module.mall.service.IMemberBehaviorLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会员行为埋点 Controller
 * 小程序端调用：/mall/behavior/report 和 /mall/behavior/batch-report
 * 管理后台：其余接口
 */
@Slf4j
@RestController
@RequestMapping("/mall/behavior")
@RequiredArgsConstructor
@Tag(name = "会员行为埋点", description = "行为上报、行为查询、RFM数据支撑")
public class MemberBehaviorController {

    private final IMemberBehaviorLogService behaviorService;

    // ===== 小程序上报接口（无需 token，但需 X-Store-Id）=====

    @Operation(summary = "单条行为上报",
            description = "小程序实时上报关键行为（加购/下单/支付）。未登录时 memberId 传 null，deviceId 必填")
    @PostMapping("/report")
    public Result<Void> report(@RequestBody MemberBehaviorLog behaviorLog,
                                @RequestAttribute(value = "userId", required = false) Long userId) {
        if (userId != null) {
            behaviorLog.setMemberId(userId);
        }
        behaviorService.report(behaviorLog);
        return Result.success();
    }

    @Operation(summary = "批量行为上报",
            description = "小程序离线缓存后批量提交，最多100条。适合浏览行为等低优先级事件")
    @PostMapping("/batch-report")
    public Result<Void> batchReport(@RequestBody List<MemberBehaviorLog> logs,
                                     @RequestAttribute(value = "userId", required = false) Long userId) {
        if (userId != null) {
            logs.forEach(l -> l.setMemberId(userId));
        }
        behaviorService.batchReport(logs);
        return Result.success();
    }

    // ===== 管理后台查询接口 =====

    @Operation(summary = "分页查询行为记录")
    @GetMapping("/page")
    public Result<Page<MemberBehaviorLog>> page(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) String behaviorType,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(behaviorService.page(memberId, behaviorType, pageNum, pageSize));
    }

    @Operation(summary = "会员行为摘要（RFM用）",
            description = "返回各行为类型的次数和金额合计，用于 RFM 计算")
    @GetMapping("/summary/{memberId}")
    public Result<List<Map<String, Object>>> summary(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "90") int days) {
        return Result.success(behaviorService.summary(memberId, days));
    }

    @Operation(summary = "会员品类偏好（推荐用）",
            description = "返回会员最近 N 天各品类浏览次数，按次数降序，用于个性化推荐")
    @GetMapping("/category-preference/{memberId}")
    public Result<List<Map<String, Object>>> categoryPreference(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "30") int days) {
        return Result.success(behaviorService.categoryPreference(memberId, days));
    }

    @Operation(summary = "热门商品排行",
            description = "最近 N 天浏览+加购次数 TOP K 的商品，用于首页推荐")
    @GetMapping("/hot-products")
    public Result<List<Map<String, Object>>> hotProducts(
            @RequestParam(defaultValue = "7") int days,
            @RequestParam(defaultValue = "10") int topK) {
        return Result.success(behaviorService.hotProducts(days, topK));
    }
}
