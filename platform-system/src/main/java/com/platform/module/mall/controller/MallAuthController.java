package com.platform.module.mall.controller;

import com.platform.common.result.Result;
import com.platform.module.mall.dto.PhoneLoginRequest;
import com.platform.module.mall.dto.WxLoginRequest;
import com.platform.module.mall.dto.WxLoginResponse;
import com.platform.module.mall.service.IMallAuthService;
import com.platform.module.mall.service.impl.MallAuthServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 小程序商城 - 认证登录Controller
 * 
 * @author platform
 * @since 2026-01-18
 */
@Slf4j
@RestController
@RequestMapping("/mall/auth")
@RequiredArgsConstructor
@Tag(name = "小程序商城 - 认证登录", description = "微信小程序登录、Token刷新等认证相关接口")
public class MallAuthController {
    
    private final IMallAuthService authService;
    private final MallAuthServiceImpl authServiceImpl;
    
    /**
     * 微信手机号授权登录（正式登录）
     */
    @Operation(summary = "手机号授权登录", description = "用户点击「手机号快速注册/登录」按钮后调用。传入wx.login()的code和getPhoneNumber的phoneCode，返回token和用户信息")
    @PostMapping("/phone-login")
    public Result<WxLoginResponse> phoneLogin(
            @Parameter(description = "手机号登录请求", required = true)
            @Valid @RequestBody PhoneLoginRequest request) {

        log.info("手机号授权登录: code={}", request.getCode());

        WxLoginResponse response = authService.phoneLogin(request);

        return Result.success(response);
    }

    /**
     * 微信小程序登录
     */
    @Operation(summary = "微信小程序登录", description = "使用微信小程序code登录，返回token和用户信息")
    @PostMapping("/wx-login")
    public Result<WxLoginResponse> wxLogin(
            @Parameter(description = "登录请求", required = true)
            @Valid @RequestBody WxLoginRequest request) {
        
        log.info("微信小程序登录: code={}", request.getCode());
        
        WxLoginResponse response = authService.wxLogin(request);
        
        return Result.success(response);
    }
    
    /**
     * 刷新Token
     */
    @Operation(summary = "刷新Token", description = "使用refreshToken刷新accessToken")
    @PostMapping("/refresh-token")
    public Result<WxLoginResponse> refreshToken(
            @Parameter(description = "刷新令牌", required = true)
            @RequestParam String refreshToken) {
        
        log.info("刷新Token");
        
        WxLoginResponse response = authService.refreshToken(refreshToken);
        
        return Result.success(response);
    }
    
    /**
     * 登出
     */
    @Operation(summary = "登出", description = "用户登出，清除token")
    @PostMapping("/logout")
    public Result<Void> logout(
            @Parameter(description = "访问令牌", required = true)
            @RequestHeader("Authorization") String token) {
        
        log.info("用户登出");
        
        authService.logout(token);
        
        return Result.success();
    }

    /**
     * 开发测试登录（直接用userId生成token，仅开发环境使用）
     * ⚠️ 仅用于开发测试！生产环境需禁用！
     */
    @Operation(summary = "开发测试登录（仅开发用）", description = "传入userId直接生成Token，方便开发调试。生产环境需禁用！支持传入storeId模拟多商家场景。")
    @GetMapping("/dev-login")
    public Result<WxLoginResponse> devLogin(
            @Parameter(description = "用户ID", required = true)
            @RequestParam(defaultValue = "1") Long userId,
            @Parameter(description = "门店ID（可选，多商家场景）")
            @RequestParam(required = false) Long storeId) {

        log.info("[DEV] 测试登录: userId={}, storeId={}", userId, storeId);
        WxLoginResponse response = authServiceImpl.devLogin(userId, storeId);
        return Result.success(response);
    }
}
