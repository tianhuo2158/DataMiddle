package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.UserCoupon;
import com.platform.module.mall.service.UserCouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户优惠券 Controller
 */
@Slf4j
@Tag(name = "用户优惠券管理")
@RestController
@RequestMapping("/mall/user-coupon")
public class UserCouponController {

    @Autowired
    private UserCouponService userCouponService;

    @Operation(summary = "领取优惠券")
    @PostMapping("/receive")
    public Result<Void> receive(
            @RequestParam Long userId,
            @RequestParam Long couponId) {
        userCouponService.receive(userId, couponId);
        Result<Void> result = Result.success();
        result.setMessage("领取成功");
        return result;
    }

    @Operation(summary = "积分兑换优惠券")
    @PostMapping("/exchange")
    public Result<Void> exchange(
            @RequestParam Long userId,
            @RequestParam Long couponId) {
        userCouponService.exchange(userId, couponId);
        Result<Void> result = Result.success();
        result.setMessage("兑换成功");
        return result;
    }

    @Operation(summary = "使用优惠券")
    @PostMapping("/use/{id}")
    public Result<Void> use(
            @PathVariable Long id,
            @RequestParam String orderNo) {
        userCouponService.use(id, orderNo);
        Result<Void> result = Result.success();
        result.setMessage("使用成功");
        return result;
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<UserCoupon> getById(@PathVariable Long id) {
        UserCoupon userCoupon = userCouponService.getById(id);
        return Result.success("查询成功", userCoupon);
    }

    @Operation(summary = "分页查询用户优惠券")
    @GetMapping("/page/user/{userId}")
    public Result<Page<UserCoupon>> pageByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String status) {
        Page<UserCoupon> page = userCouponService.pageByUserId(current, size, userId, status);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "获取用户可用优惠券")
    @GetMapping("/available-list/{userId}")
    public Result<List<UserCoupon>> getAvailableList(@PathVariable Long userId) {
        List<UserCoupon> list = userCouponService.getAvailableList(userId);
        return Result.success("查询成功", list);
    }
}
