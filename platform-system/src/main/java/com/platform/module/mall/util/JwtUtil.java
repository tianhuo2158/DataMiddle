package com.platform.module.mall.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类 (适配 JJWT 0.12.x)
 */
@Slf4j
@Component
public class JwtUtil {
    
    @Value("${jwt.secret:yunmulian_supply_chain_secret_key_2026}")
    private String secret;
    
    @Value("${jwt.expiration:7200000}") // 默认2小时
    private Long expiration;
    
    @Value("${jwt.refresh-expiration:604800000}") // 默认7天
    private Long refreshExpiration;
    
    /**
     * 生成访问令牌
     */
    public String generateToken(Long userId, String openid) {
        return generateToken(userId, openid, null);
    }

    /**
     * 生成访问令牌（含 storeId，多商家版）
     */
    public String generateToken(Long userId, String openid, Long storeId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("openid", openid);
        claims.put("type", "access");
        if (storeId != null) {
            claims.put("storeId", storeId);
        }
        return createToken(claims, expiration);
    }
    
    /**
     * 生成刷新令牌
     */
    public String generateRefreshToken(Long userId, String openid) {
        return generateRefreshToken(userId, openid, null);
    }

    /**
     * 生成刷新令牌（含 storeId，多商家版）
     */
    public String generateRefreshToken(Long userId, String openid, Long storeId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("openid", openid);
        claims.put("type", "refresh");
        if (storeId != null) {
            claims.put("storeId", storeId);
        }
        return createToken(claims, refreshExpiration);
    }
    
    /**
     * 创建token (JJWT 0.12.x 新API)
     */
    private String createToken(Map<String, Object> claims, Long expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.builder()
                .claims(claims)  // 0.12.x 使用 claims() 而不是 setClaims()
                .issuedAt(now)   // 0.12.x 使用 issuedAt() 而不是 setIssuedAt()
                .expiration(expiryDate)  // 0.12.x 使用 expiration() 而不是 setExpiration()
                .signWith(key)   // 0.12.x 简化了 signWith()，不需要指定算法
                .compact();
    }
    
    /**
     * 从token中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? Long.valueOf(claims.get("userId").toString()) : null;
    }
    
    /**
     * 从token中获取openid
     */
    public String getOpenidFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? claims.get("openid").toString() : null;
    }

    /**
     * 从token中获取storeId（多商家版，老token中无此字段则返回null）
     */
    public Long getStoreIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims == null) return null;
        Object storeId = claims.get("storeId");
        return storeId != null ? Long.valueOf(storeId.toString()) : null;
    }
    
    /**
     * 验证token是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims != null && !isTokenExpired(claims);
        } catch (Exception e) {
            log.error("验证token失败", e);
            return false;
        }
    }
    
    /**
     * 从token中获取Claims (JJWT 0.12.x 新API)
     */
    private Claims getClaimsFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            // 0.12.x 使用 parser() 而不是 parserBuilder()
            return Jwts.parser()
                    .verifyWith(key)  // 0.12.x 使用 verifyWith() 而不是 setSigningKey()
                    .build()
                    .parseSignedClaims(token)  // 0.12.x 使用 parseSignedClaims() 而不是 parseClaimsJws()
                    .getPayload();  // 0.12.x 使用 getPayload() 而不是 getBody()
        } catch (Exception e) {
            log.error("解析token失败", e);
            return null;
        }
    }
    
    /**
     * 判断token是否过期
     */
    private boolean isTokenExpired(Claims claims) {
        Date expiration = claims.getExpiration();
        return expiration.before(new Date());
    }
}
