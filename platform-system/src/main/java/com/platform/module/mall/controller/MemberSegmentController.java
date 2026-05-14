package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MemberSegment;
import com.platform.module.mall.service.IMemberSegmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会员分群管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/member-segment")
@RequiredArgsConstructor
@Tag(name = "会员分群管理", description = "分群定义、规则引擎、定向发券")
public class MemberSegmentController {

    private final IMemberSegmentService segmentService;

    @Operation(summary = "分页查询分群列表")
    @GetMapping("/page")
    public Result<Page<MemberSegment>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String segmentName) {
        return Result.success(segmentService.page(current, size, segmentName));
    }

    @Operation(summary = "创建分群")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody MemberSegment segment) {
        segmentService.create(segment);
        return Result.success();
    }

    @Operation(summary = "更新分群配置")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody MemberSegment segment) {
        segmentService.update(segment);
        return Result.success();
    }

    @Operation(summary = "删除分群")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        segmentService.delete(id);
        return Result.success();
    }

    @Operation(summary = "刷新分群（重新执行规则计算会员）")
    @PostMapping("/{segmentId}/refresh")
    public Result<Integer> refresh(@PathVariable Long segmentId) {
        int count = segmentService.refreshSegment(segmentId);
        return Result.success(count);
    }

    @Operation(summary = "预估分群人数（不落库，实时计算）")
    @PostMapping("/estimate")
    public Result<Integer> estimate(@RequestBody Map<String, String> req) {
        String rulesJson = req.get("rulesJson");
        int count = segmentService.estimateCount(rulesJson);
        return Result.success(count);
    }

    @Operation(summary = "查询分群内会员ID列表")
    @GetMapping("/{segmentId}/member-ids")
    public Result<List<Long>> memberIds(@PathVariable Long segmentId) {
        return Result.success(segmentService.getMemberIds(segmentId));
    }

    @Operation(summary = "定向发券：给分群内所有会员发放指定优惠券")
    @PostMapping("/send-coupon")
    public Result<Integer> sendCoupon(@RequestBody Map<String, Object> req) {
        Long segmentId = Long.parseLong(req.get("segmentId").toString());
        Long couponTemplateId = Long.parseLong(req.get("couponTemplateId").toString());
        String operator = (String) req.getOrDefault("operator", "admin");
        int successCount = segmentService.sendCouponToSegment(segmentId, couponTemplateId, operator);
        return Result.success(successCount);
    }

    @Operation(summary = "分群效果统计")
    @GetMapping("/{segmentId}/stats")
    public Result<Map<String, Object>> stats(@PathVariable Long segmentId) {
        return Result.success(segmentService.getSegmentStats(segmentId));
    }
}
