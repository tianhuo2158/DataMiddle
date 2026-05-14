package com.platform.module.mall.controller;

import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallMemberAddress;
import com.platform.module.mall.service.IMallMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 小程序端地址接口兼容 Controller
 * <p>
 * 兼容小程序调用 /mall/address/* 路径（无 /member/ 前缀）
 * 实际逻辑委托给 MallMemberController 中的 address 方法
 */
@Slf4j
@RestController
@RequestMapping("/mall/address")
@RequiredArgsConstructor
@Tag(name = "小程序-地址兼容接口", description = "兼容 /mall/address/* 路径，委托给 /mall/member/address/*")
public class MallAddressAliasController {

    private final IMallMemberService memberService;

    /**
     * 获取默认收货地址（兼容 /mall/address/default）
     * 小程序 product/detail.js 调用此路径
     */
    @Operation(summary = "获取默认收货地址（兼容路径）", description = "等同于 /mall/member/address/default")
    @GetMapping("/default")
    public Result<MallMemberAddress> defaultAddress(
            @RequestAttribute("userId") Long userId) {
        log.info("查询默认地址（alias）: userId={}", userId);
        MallMemberAddress address = memberService.getDefaultAddress(userId);
        return Result.success(address);
    }
}
