package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallMemberCoupon;
import com.platform.module.mall.service.IMallMemberCouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Member Coupon Management Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/member-coupon")
@RequiredArgsConstructor
@Tag(name = "Member Coupon Management", description = "Member coupon management")
public class MallMemberCouponController {

    private final IMallMemberCouponService couponService;

    /**
     * Get available coupons (for member to receive)
     */
    @Operation(summary = "Get available coupons", description = "Query coupons that member can receive")
    @GetMapping("/available")
    public Result<List<MallMemberCoupon>> getAvailable(
            @Parameter(description = "Member ID", required = true) @RequestParam Long userId,
            @Parameter(description = "Member level") @RequestParam(required = false) Integer memberLevel) {
        
        log.info("Query available coupons: memberId={}, memberLevel={}", userId, memberLevel);
        
        List<MallMemberCoupon> coupons = couponService.getAvailableCoupons(userId, memberLevel);
        return Result.success("Query successful", coupons);
    }

    /**
     * Get coupon by ID
     */
    @Operation(summary = "Get coupon by ID", description = "Query coupon template details")
    @GetMapping("/{id}")
    public Result<MallMemberCoupon> getById(
            @Parameter(description = "Coupon ID", required = true)
            @PathVariable Long id) {
        
        log.info("Query coupon: id={}", id);
        MallMemberCoupon coupon = couponService.getById(id);
        
        if (coupon == null) {
            return Result.error("Coupon not found");
        }
        
        return Result.success("Query successful", coupon);
    }

    /**
     * Paginated query (Admin)
     */
    @Operation(summary = "Paginated query", description = "Paginated query of coupon templates")
    @GetMapping("/page")
    public Result<Page<MallMemberCoupon>> page(
            @Parameter(description = "Page number") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "Coupon name") @RequestParam(required = false) String couponName,
            @Parameter(description = "Coupon type") @RequestParam(required = false) String couponType) {
        
        log.info("Paginated query coupons: pageNum={}, pageSize={}, couponName={}, couponType={}", 
                 pageNum, pageSize, couponName, couponType);
        
        Page<MallMemberCoupon> page = couponService.page(pageNum, pageSize, couponName, couponType);
        return Result.success("Query successful", page);
    }

    /**
     * Create coupon (Admin)
     */
    @Operation(summary = "Create coupon", description = "Create a new coupon template")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody MallMemberCoupon coupon) {
        log.info("Create coupon: {}", coupon.getCouponName());
        
        boolean success = couponService.create(coupon);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Created successfully");
            return result;
        } else {
            return Result.fail("Creation failed");
        }
    }

    /**
     * Update coupon (Admin)
     */
    @Operation(summary = "Update coupon", description = "Update coupon template information")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody MallMemberCoupon coupon) {
        log.info("Update coupon: id={}", coupon.getId());
        
        boolean success = couponService.update(coupon);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Updated successfully");
            return result;
        } else {
            return Result.fail("Update failed");
        }
    }

    /**
     * Enable/Disable coupon (Admin)
     */
    @Operation(summary = "Update coupon status", description = "Enable or disable a coupon")
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(
            @Parameter(description = "Coupon ID", required = true) @PathVariable Long id,
            @Parameter(description = "Status: 1=Enabled, 0=Disabled", required = true) @RequestParam Integer status) {
        
        log.info("Update coupon status: id={}, status={}", id, status);
        
        boolean success = couponService.updateStatus(id, status);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Updated successfully");
            return result;
        } else {
            return Result.fail("Update failed");
        }
    }

    /**
     * Delete coupon (Admin)
     */
    @Operation(summary = "Delete coupon", description = "Delete a coupon template")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "Coupon ID", required = true)
            @PathVariable Long id) {
        
        log.info("Delete coupon: id={}", id);
        
        boolean success = couponService.deleteById(id);
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Deleted successfully");
            return result;
        } else {
            return Result.fail("Deletion failed");
        }
    }
}
