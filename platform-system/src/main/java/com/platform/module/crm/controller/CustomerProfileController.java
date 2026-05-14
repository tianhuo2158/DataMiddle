package com.platform.module.crm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.crm.entity.CustomerProfile;
import com.platform.module.crm.service.CustomerProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 客户画像控制器
 */
@Tag(name = "CRM-客户画像管理")
@RestController
@RequestMapping("/crm/profile")
@RequiredArgsConstructor
public class CustomerProfileController {

    private final CustomerProfileService profileService;

    @Operation(summary = "分页查询客户画像")
    @GetMapping("/page")
    public Result<IPage<CustomerProfile>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "客户等级 S/A/B/C/D") @RequestParam(required = false) String customerLevel,
            @Parameter(description = "关键词(客户编码/标签)") @RequestParam(required = false) String keyword) {
        Page<CustomerProfile> page = new Page<>(current, size);
        return Result.success("查询成功", profileService.pageList(page, customerLevel, keyword));
    }

    @Operation(summary = "根据客户ID获取画像")
    @GetMapping("/customer/{customerId}")
    public Result<CustomerProfile> getByCustomerId(@PathVariable Long customerId) {
        CustomerProfile profile = profileService.getByCustomerId(customerId);
        return Result.success("查询成功", profile);
    }

    @Operation(summary = "手动刷新客户画像(重新计算RFM)")
    @PostMapping("/refresh/{customerId}")
    public Result<CustomerProfile> refreshProfile(@PathVariable Long customerId) {
        CustomerProfile profile = profileService.refreshProfile(customerId);
        return Result.success("刷新成功", profile);
    }

    @Operation(summary = "统计各等级客户数量")
    @GetMapping("/statistics/level")
    public Result<Map<String, Long>> countByLevel() {
        return Result.success(profileService.countByLevel());
    }

    @Operation(summary = "模拟订单触发画像更新(测试用)")
    @PostMapping("/simulate-order")
    public Result<Void> simulateOrder(
            @RequestParam Long customerId,
            @RequestParam String orderNo,
            @RequestParam BigDecimal orderAmount,
            @RequestParam(required = false) String categoryCode) {
        profileService.updateProfileByOrder(customerId, orderNo, orderAmount, categoryCode);
        Result<Void> result = Result.success();
        result.setMessage("画像已更新");
        return result;
    }
}
