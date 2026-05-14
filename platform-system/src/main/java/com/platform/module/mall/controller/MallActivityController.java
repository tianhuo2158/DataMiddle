package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.ActivitySignup;
import com.platform.module.mall.entity.MarketingActivity;
import com.platform.module.mall.service.ActivitySignupService;
import com.platform.module.mall.service.MarketingActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序端活动接口（兼容路径 /mall/activity/*）
 * <p>
 * 与管理端 /mall/marketing/activity 路径区分，提供小程序专用接口：
 * - 活动列表/详情查询
 * - Banner 广告位查询
 * - 活动报名/签到/我的报名
 */
@Slf4j
@RestController
@RequestMapping("/mall/activity")
@RequiredArgsConstructor
@Tag(name = "小程序-活动中心", description = "小程序端营销活动查询、报名、签到")
public class MallActivityController {

    private final MarketingActivityService marketingActivityService;
    private final ActivitySignupService activitySignupService;

    /**
     * 分页查询活动列表（小程序端）
     */
    @Operation(summary = "查询活动列表", description = "小程序端查询进行中的营销活动，支持类型筛选")
    @GetMapping("/page")
    public Result<Page<MarketingActivity>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        try {
            LambdaQueryWrapper<MarketingActivity> wrapper = new LambdaQueryWrapper<>();
            if (type != null && !type.isBlank()) {
                wrapper.eq(MarketingActivity::getActivityType, type);
            }
            if (status != null && !status.isBlank()) {
                wrapper.eq(MarketingActivity::getStatus, status);
            } else {
                wrapper.eq(MarketingActivity::getStatus, "ACTIVE");
            }
            wrapper.le(MarketingActivity::getStartTime, LocalDateTime.now());
            wrapper.ge(MarketingActivity::getEndTime, LocalDateTime.now());
            wrapper.orderByDesc(MarketingActivity::getPriority, MarketingActivity::getCreateTime);
            Page<MarketingActivity> page = marketingActivityService.page(new Page<>(current, size), wrapper);
            return Result.success("查询成功", page);
        } catch (Exception e) {
            log.error("查询活动列表失败", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    /**
     * 活动列表（简单列表，兼容 /mall/activity/list 调用）
     */
    @Operation(summary = "查询活动列表（无分页）", description = "查询当前进行中的活动，status=1 表示进行中")
    @GetMapping("/list")
    public Result<List<MarketingActivity>> list(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            LambdaQueryWrapper<MarketingActivity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MarketingActivity::getStatus, "ACTIVE");
            wrapper.le(MarketingActivity::getStartTime, LocalDateTime.now());
            wrapper.ge(MarketingActivity::getEndTime, LocalDateTime.now());
            wrapper.orderByDesc(MarketingActivity::getPriority, MarketingActivity::getCreateTime);
            wrapper.last("LIMIT " + pageSize);
            List<MarketingActivity> list = marketingActivityService.list(wrapper);
            return Result.success("查询成功", list);
        } catch (Exception e) {
            log.error("查询活动列表失败", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    /**
     * 查询活动详情
     */
    @Operation(summary = "活动详情", description = "根据ID查询活动详情")
    @GetMapping("/{id}")
    public Result<MarketingActivity> getById(@PathVariable Long id) {
        try {
            MarketingActivity activity = marketingActivityService.getById(id);
            if (activity == null) return Result.fail("活动不存在");
            return Result.success("查询成功", activity);
        } catch (Exception e) {
            log.error("查询活动详情失败 id={}", id, e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取 Banner 广告位活动（小程序首页轮播图）
     */
    @Operation(summary = "获取 Banner 活动列表", description = "首页轮播图推荐活动，最多返回5个")
    @GetMapping("/banners")
    public Result<List<Map<String, Object>>> banners() {
        try {
            LambdaQueryWrapper<MarketingActivity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MarketingActivity::getStatus, "ACTIVE");
            wrapper.isNotNull(MarketingActivity::getCoverImage);
            wrapper.ne(MarketingActivity::getCoverImage, "");
            wrapper.orderByDesc(MarketingActivity::getPriority, MarketingActivity::getCreateTime);
            wrapper.last("LIMIT 5");
            List<MarketingActivity> activities = marketingActivityService.list(wrapper);
            List<Map<String, Object>> banners = new ArrayList<>();
            for (MarketingActivity a : activities) {
                Map<String, Object> banner = new HashMap<>();
                banner.put("id", a.getId());
                banner.put("title", a.getActivityName());
                banner.put("imageUrl", a.getCoverImage());
                banner.put("activityType", a.getActivityType());
                banner.put("linkType", "activity");
                banner.put("linkId", a.getId());
                banners.add(banner);
            }
            return Result.success("查询成功", banners);
        } catch (Exception e) {
            log.error("查询 Banner 失败", e);
            return Result.success("查询成功", new ArrayList<>());
        }
    }

    /**
     * 活动报名（signup）
     * payType=POINTS: 积分报名，自动扣减积分；
     * payType=FEE: 现金报名，生成报名订单号等待支付
     */
    @Operation(summary = "活动报名", description = "用户参与活动报名，需要登录。payType=POINTS积分报名；payType=FEE付费报名")
    @PostMapping("/signup")
    public Result<Map<String, Object>> signup(
            @RequestBody Map<String, Object> params,
            @RequestAttribute("userId") Long userId) {
        try {
            Long activityId = Long.valueOf(params.get("activityId").toString());
            String payType = params.containsKey("payType") ? params.get("payType").toString() : "FREE";

            if ("POINTS".equals(payType)) {
                int points = params.containsKey("points")
                        ? Integer.parseInt(params.get("points").toString()) : 0;
                ActivitySignup signup = activitySignupService.signupWithPoints(userId, activityId, points);
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("signupId", signup.getId());
                result.put("activityId", activityId);
                result.put("signupStatus", signup.getSignupStatus());
                result.put("checkinCode", signup.getCheckinCode());
                return Result.success("报名成功", result);

            } else if ("FEE".equals(payType)) {
                java.math.BigDecimal fee = params.containsKey("fee")
                        ? new java.math.BigDecimal(params.get("fee").toString())
                        : java.math.BigDecimal.ZERO;
                Map<String, Object> result = activitySignupService.signupWithFee(userId, activityId, fee);
                result.put("success", true);
                return Result.success("报名成功", result);

            } else {
                // FREE - 免费报名
                ActivitySignup signup = activitySignupService.signupWithPoints(userId, activityId, 0);
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("signupId", signup.getId());
                return Result.success("报名成功", result);
            }
        } catch (RuntimeException e) {
            log.warn("[ActivitySignup] Failed: userId={}, reason={}", 
                params.getOrDefault("activityId", "?"), e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("活动报名失败", e);
            return Result.fail("报名失败：" + e.getMessage());
        }
    }

    /**
     * 活动签到（checkin）
     * 用户到场输入签到码或扫码完成签到
     */
    @Operation(summary = "活动签到", description = "到场后输入签到码核验，完成签到。传 signupId + checkinCode")
    @PostMapping("/checkin")
    public Result<Map<String, Object>> checkin(
            @RequestBody Map<String, Object> params,
            @RequestAttribute("userId") Long userId) {
        try {
            Long signupId = params.containsKey("signupId")
                    ? Long.valueOf(params.get("signupId").toString()) : null;
            String checkinCode = params.containsKey("checkinCode")
                    ? params.get("checkinCode").toString() : null;
            if (signupId == null) return Result.fail("signupId不能为空");
            activitySignupService.checkin(signupId, userId, checkinCode);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "签到成功！");
            return Result.success("签到成功", result);
        } catch (RuntimeException e) {
            log.warn("[ActivityCheckin] Failed: userId={}, reason={}", userId, e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("活动签到失败", e);
            return Result.fail("签到失败：" + e.getMessage());
        }
    }

    /**
     * 我的报名列表（my-signups）
     */
    @Operation(summary = "我的报名列表", description = "查询当前用户参与的活动报名记录，含活动详情及签到状态")
    @GetMapping("/my-signups")
    public Result<List<Map<String, Object>>> mySignups(
            @RequestAttribute("userId") Long userId) {
        try {
            List<Map<String, Object>> signups = activitySignupService.mySignups(userId);
            return Result.success("查询成功", signups);
        } catch (Exception e) {
            log.error("查询我的报名失败", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }
}
