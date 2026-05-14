package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MemberPoints;
import com.platform.module.mall.service.MemberPointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 会员积分 Controller
 */
@Slf4j
@Tag(name = "会员积分管理（Phase1）")
@RestController
@RequestMapping("/mall/points-management")
public class MemberPointsController {

    @Autowired
    private MemberPointsService memberPointsService;

    @Operation(summary = "根据用户ID查询积分")
    @GetMapping("/by-user/{userId}")
    public Result<MemberPoints> getByUserId(@PathVariable Long userId) {
        MemberPoints memberPoints = memberPointsService.getByUserId(userId);
        return Result.success("查询成功", memberPoints);
    }

    @Operation(summary = "增加积分")
    @PostMapping("/add")
    public Result<Void> addPoints(
            @RequestParam Long userId,
            @RequestParam Integer points,
            @RequestParam String remark) {
        memberPointsService.addPoints(userId, points, remark);
        Result<Void> result = Result.success();
        result.setMessage("增加积分成功");
        return result;
    }

    @Operation(summary = "扣减积分")
    @PostMapping("/deduct")
    public Result<Void> deductPoints(
            @RequestParam Long userId,
            @RequestParam Integer points,
            @RequestParam String remark) {
        memberPointsService.deductPoints(userId, points, remark);
        Result<Void> result = Result.success();
        result.setMessage("扣减积分成功");
        return result;
    }

    @Operation(summary = "积分兑换")
    @PostMapping("/exchange")
    public Result<Void> exchange(
            @RequestParam Long userId,
            @RequestParam Integer points,
            @RequestParam String itemName) {
        memberPointsService.exchange(userId, points, itemName);
        Result<Void> result = Result.success();
        result.setMessage("兑换成功");
        return result;
    }

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<Page<MemberPoints>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String levelCode) {
        Page<MemberPoints> page = memberPointsService.page(current, size, userId, levelCode);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "管理端-积分调整", description = "CRM后台调整会员积分，changeType: ADJUST_ADD/ADJUST_DEDUCT")
    @PostMapping("/adjust")
    public Result<Void> adjust(@RequestBody Map<String, Object> req) {
        Long memberId = Long.parseLong(req.get("memberId").toString());
        String changeType = req.getOrDefault("changeType", "ADJUST_ADD").toString();
        int changePoints = Integer.parseInt(req.get("changePoints").toString());
        String remark = req.getOrDefault("remark", "管理端调整").toString();
        if (changePoints > 0) {
            memberPointsService.addPoints(memberId, changePoints, remark);
        } else if (changePoints < 0) {
            memberPointsService.deductPoints(memberId, -changePoints, remark);
        }
        Result<Void> result = Result.success();
        result.setMessage("积分调整成功");
        return result;
    }
}
