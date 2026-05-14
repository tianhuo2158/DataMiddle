package com.platform.module.system.controller;

import com.platform.common.result.Result;
import com.platform.module.system.dto.LoginRequest;
import com.platform.module.system.service.AuthService;
import com.platform.module.system.vo.LoginResponse;
import com.platform.module.system.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证Controller
 *
 * @author platform
 * @since 2026-02-13
 */
@Slf4j
@RestController
@RequestMapping("/system/auth")
@Tag(name = "系统认证", description = "用户登录、登出、Token刷新等")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return Result.success("登录成功", response);
        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage());
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public Result<Void> logout(@RequestAttribute("userId") Long userId) {
        try {
            authService.logout(userId);
            return Result.success("登出成功", null);
        } catch (Exception e) {
            log.error("登出失败: {}", e.getMessage());
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh")
    @Operation(summary = "刷新Token")
    public Result<Map<String, String>> refreshToken(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken == null || refreshToken.isEmpty()) {
                return Result.fail("刷新令牌不能为空");
            }

            String newAccessToken = authService.refreshToken(refreshToken);
            return Result.success("刷新成功", Map.of("accessToken", newAccessToken));
        } catch (Exception e) {
            log.error("刷新Token失败: {}", e.getMessage());
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<UserInfoVO> getCurrentUserInfo(@RequestAttribute("userId") Long userId) {
        try {
            UserInfoVO userInfo = authService.getCurrentUserInfo(userId);
            return Result.success("查询成功", userInfo);
        } catch (Exception e) {
            log.error("获取用户信息失败: {}", e.getMessage());
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    @Operation(summary = "修改密码")
    public Result<Void> changePassword(
            @RequestAttribute("userId") Long userId,
            @RequestBody Map<String, String> request) {
        try {
            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");

            if (oldPassword == null || oldPassword.isEmpty()) {
                return Result.fail("原密码不能为空");
            }
            if (newPassword == null || newPassword.isEmpty()) {
                return Result.fail("新密码不能为空");
            }

            authService.changePassword(userId, oldPassword, newPassword);
            return Result.success("密码修改成功", null);
        } catch (Exception e) {
            log.error("修改密码失败: {}", e.getMessage());
            return Result.fail(e.getMessage());
        }
    }
}
