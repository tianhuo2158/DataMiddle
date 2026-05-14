package com.platform.module.mall.controller;

import com.platform.common.result.Result;
import com.platform.module.mall.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Mall测试接口
 * 仅用于开发测试，生产环境应移除
 * 
 * @author platform
 * @since 2026-02-09
 */
@Slf4j
@RestController
@RequestMapping("/mall-test")
@Tag(name = "Mall测试接口", description = "仅用于开发测试")
@RequiredArgsConstructor
public class MallTestController {
    
    private final JwtUtil jwtUtil;
    
    /**
     * 测试登录 - 直接生成Token
     * 仅用于测试，跳过真实的用户验证
     */
    @PostMapping("/login")
    @Operation(summary = "测试登录", description = "开发测试用，直接生成Token")
    public Result<String> testLogin(@RequestParam Long userId) {
        try {
            log.info("测试登录请求: userId={}", userId);
            
            // 生成测试Token
            String openid = "test_openid_" + userId;
            String token = jwtUtil.generateToken(userId, openid);
            
            log.info("生成测试Token成功: userId={}, token长度={}", userId, token.length());
            
            return Result.success("登录成功", token);
            
        } catch (Exception e) {
            log.error("生成测试Token失败", e);
            return Result.fail("生成Token失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证Token - 用于调试Token是否有效
     */
    @GetMapping("/verify-token")
    @Operation(summary = "验证Token", description = "验证Token是否有效")
    public Result<Map<String, Object>> verifyToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.fail("Authorization Header格式错误");
            }
            
            String token = authHeader.substring(7);
            
            boolean valid = jwtUtil.validateToken(token);
            
            if (!valid) {
                return Result.fail("Token无效或已过期");
            }
            
            Long userId = jwtUtil.getUserIdFromToken(token);
            String openid = jwtUtil.getOpenidFromToken(token);
            
            Map<String, Object> data = new HashMap<>();
            data.put("valid", true);
            data.put("userId", userId);
            data.put("openid", openid);
            
            return Result.success("Token有效", data);
            
        } catch (Exception e) {
            log.error("验证Token失败", e);
            return Result.fail("Token验证失败: " + e.getMessage());
        }
    }
}
