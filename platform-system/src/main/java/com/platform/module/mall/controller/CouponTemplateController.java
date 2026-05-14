package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.CouponTemplate;
import com.platform.module.mall.service.CouponTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优惠券模板 Controller
 */
@Slf4j
@Tag(name = "优惠券模板管理")
@RestController
@RequestMapping("/mall/coupon-template")
public class CouponTemplateController {

    @Autowired
    private CouponTemplateService couponTemplateService;

    @Operation(summary = "创建优惠券模板")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody CouponTemplate couponTemplate) {
        couponTemplateService.create(couponTemplate);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    @Operation(summary = "更新优惠券模板")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody CouponTemplate couponTemplate) {
        couponTemplateService.update(couponTemplate);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    @Operation(summary = "删除优惠券模板")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        couponTemplateService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<CouponTemplate> getById(@PathVariable Long id) {
        CouponTemplate couponTemplate = couponTemplateService.getById(id);
        return Result.success("查询成功", couponTemplate);
    }

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<Page<CouponTemplate>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String couponName,
            @RequestParam(required = false) String couponType,
            @RequestParam(required = false) Integer status) {
        Page<CouponTemplate> page = couponTemplateService.page(current, size, couponName, couponType, status);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "根据积分查询可兑换的优惠券")
    @GetMapping("/by-points/{points}")
    public Result<List<CouponTemplate>> getByPoints(@PathVariable Integer points) {
        List<CouponTemplate> list = couponTemplateService.getByPoints(points);
        return Result.success("查询成功", list);
    }

    @Operation(summary = "获取所有可用的优惠券")
    @GetMapping("/available-list")
    public Result<List<CouponTemplate>> getAvailableList() {
        List<CouponTemplate> list = couponTemplateService.getAvailableList();
        return Result.success("查询成功", list);
    }
}
