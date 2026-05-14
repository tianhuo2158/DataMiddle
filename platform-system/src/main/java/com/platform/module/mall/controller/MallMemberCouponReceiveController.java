package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallMemberCouponReceive;
import com.platform.module.mall.service.IMallMemberCouponReceiveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Member Coupon Receive Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/my-coupon")
@RequiredArgsConstructor
@Tag(name = "My Coupons", description = "Member coupon receiving and usage")
public class MallMemberCouponReceiveController {

    private final IMallMemberCouponReceiveService couponReceiveService;

    /**
     * Receive coupon
     */
    @Operation(summary = "Receive coupon", description = "Member receives a coupon")
    @PostMapping("/receive")
    public Result<Void> receive(
            @Parameter(description = "Member ID", required = true) @RequestAttribute Long userId,
            @Parameter(description = "Coupon ID", required = true) @RequestParam Long couponId) {
        
        log.info("Receive coupon: memberId={}, couponId={}", userId, couponId);
        
        boolean success = couponReceiveService.receiveCoupon(userId, couponId, "MANUAL");
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Received successfully");
            return result;
        } else {
            return Result.fail("Failed to receive coupon");
        }
    }

    /**
     * Get my coupons
     */
    @Operation(summary = "Get my coupons", description = "Query member's coupon list")
    @GetMapping("/list")
    public Result<Page<MallMemberCouponReceive>> list(
            @Parameter(description = "Member ID", required = true) @RequestAttribute Long userId,
            @Parameter(description = "Status: 1=Unused, 2=Used, 3=Expired") @RequestParam(required = false) Integer status,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer pageSize) {
        
        log.info("Query my coupons: memberId={}, status={}, pageNum={}, pageSize={}", 
                 userId, status, pageNum, pageSize);
        
        Page<MallMemberCouponReceive> page = couponReceiveService.getMyCoupons(userId, status, pageNum, pageSize);
        return Result.success("Query successful", page);
    }

    /**
     * Get available coupons for order
     */
    @Operation(summary = "Get available coupons for order", description = "Query coupons available for current order")
    @GetMapping("/available-for-order")
    public Result<List<MallMemberCouponReceive>> getAvailableForOrder(
            @Parameter(description = "Member ID", required = true) @RequestAttribute Long userId,
            @Parameter(description = "Product IDs (comma separated)") @RequestParam(required = false) String productIds,
            @Parameter(description = "Total amount", required = true) @RequestParam BigDecimal totalAmount) {
        
        log.info("Query available coupons for order: memberId={}, totalAmount={}", userId, totalAmount);
        
        List<MallMemberCouponReceive> coupons = couponReceiveService.getAvailableForOrder(userId, productIds, totalAmount);
        return Result.success("Query successful", coupons);
    }

    /**
     * Use coupon (called when order is placed)
     */
    @Operation(summary = "Use coupon", description = "Use a coupon when placing order")
    @PostMapping("/use")
    public Result<Void> use(
            @Parameter(description = "Receive ID", required = true) @RequestParam Long receiveId,
            @Parameter(description = "Order No", required = true) @RequestParam String orderNo) {
        
        log.info("Use coupon: receiveId={}, orderNo={}", receiveId, orderNo);
        
        boolean success = couponReceiveService.useCoupon(receiveId, orderNo);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Coupon used successfully");
            return result;
        } else {
            return Result.fail("Failed to use coupon");
        }
    }

    /**
     * Return coupon (called when order is cancelled)
     */
    @Operation(summary = "Return coupon", description = "Return coupon when order is cancelled")
    @PostMapping("/return")
    public Result<Void> returnCoupon(
            @Parameter(description = "Order No", required = true) @RequestParam String orderNo) {
        
        log.info("Return coupon: orderNo={}", orderNo);
        
        boolean success = couponReceiveService.returnCoupon(orderNo);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Coupon returned successfully");
            return result;
        } else {
            return Result.fail("Failed to return coupon");
        }
    }

    /**
     * Get coupon by receive code
     */
    @Operation(summary = "Get coupon by receive code", description = "Query coupon details by receive code")
    @GetMapping("/by-code/{receiveCode}")
    public Result<MallMemberCouponReceive> getByReceiveCode(
            @Parameter(description = "Receive code", required = true)
            @PathVariable String receiveCode) {
        
        log.info("Query coupon by receive code: receiveCode={}", receiveCode);
        
        MallMemberCouponReceive receive = couponReceiveService.getByReceiveCode(receiveCode);
        
        if (receive == null) {
            return Result.error("Coupon not found");
        }
        
        return Result.success("Query successful", receive);
    }
}
