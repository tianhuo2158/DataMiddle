package com.platform.module.system.interceptor;

import com.platform.module.system.util.SystemJwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 系统后台认证拦截器
 * 验证JWT Token并提取用户信息
 *
 * @author platform
 * @since 2026-02-13
 */
@Slf4j
@Component
public class SystemAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private SystemJwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从Header中获取Token
        String token = request.getHeader("Authorization");
        
        if (token == null || token.isEmpty()) {
            log.warn("请求未携带Token: {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未授权，请先登录\"}");
            return false;
        }

        // 2. 移除 "Bearer " 前缀（如果有）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 3. 验证Token
        if (!jwtUtil.validateToken(token)) {
            log.warn("Token无效或已过期: {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\"}");
            return false;
        }

        // 4. 提取用户信息并注入到Request
        Long userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);

        if (userId == null) {
            log.warn("Token中无法提取用户信息: {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"Token无效\"}");
            return false;
        }

        request.setAttribute("userId", userId);
        request.setAttribute("username", username);

        log.debug("认证成功: userId={}, username={}, uri={}", userId, username, request.getRequestURI());

        return true;
    }
}
