package com.platform.module.test.controller;

import com.platform.common.result.Result;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试Controller - 仅用于开发测试
 */
@RestController
@RequestMapping("/test")
@Tag(name = "测试接口", description = "仅用于开发测试")
public class TestController {
    
    @Value("${jwt.secret:yunmulian_supply_chain_secret_key_2026}")
    private String jwtSecret;
    
    @Value("${jwt.expiration:86400000}")
    private Long jwtExpiration;
    
    /**
     * 测试登录 - 直接生成Token（仅用于测试）
     */
    @PostMapping("/login")
    @Operation(summary = "测试登录", description = "生成测试Token，仅用于开发测试")
    public Result<String> testLogin(@RequestParam(defaultValue = "1") Long userId) {
        try {
            // 生成JWT Token
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", userId);
            claims.put("openid", "test_openid_" + userId); // 添加测试openid
            claims.put("type", "access");
            
            String token = Jwts.builder()
                    .claims(claims)
                    .subject(String.valueOf(userId))
                    .issuedAt(new Date())
                    .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                    .signWith(key)
                    .compact();
            
            return Result.success("生成测试Token成功", token);
        } catch (Exception e) {
            return Result.fail("生成Token失败: " + e.getMessage());
        }
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查")
    public Result<String> health() {
        return Result.success("Service is running", "OK");
    }
}
