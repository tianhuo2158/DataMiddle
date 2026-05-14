package com.platform.module.mall.interceptor;

import com.platform.module.mall.context.StoreContext;
import com.platform.module.mall.util.JwtUtil;
import com.platform.module.system.util.SystemJwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 小程序商城 - 认证 + 门店上下文拦截器
 *
 * 支持双 Token 验证：
 *   1. 优先用小程序 JWT Token（微信小程序端）
 *   2. 失败后尝试系统后台 JWT Token（管理后台访问商城接口）
 *
 * @author platform
 * @since 2026-04-29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MallAuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final SystemJwtUtil systemJwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // ── 1. 解析 X-Store-Id Header（不强制，公开接口也可以无此Header）
        String storeIdHeader = request.getHeader("X-Store-Id");
        if (storeIdHeader != null && !storeIdHeader.isBlank()) {
            try {
                StoreContext.setStoreId(Long.valueOf(storeIdHeader));
                log.debug("StoreContext set from header: storeId={}", storeIdHeader);
            } catch (NumberFormatException e) {
                log.warn("X-Store-Id header is not a valid number: {}", storeIdHeader);
            }
        }

        // ── 2. 解析 JWT Token
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or malformed Authorization header: {}", authHeader);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或Token已过期\"}");
            return false;
        }

        String token = authHeader.substring(7);

        // ── 3. 先尝试小程序 Token 验证
        if (jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getUserIdFromToken(token);
            String openid = jwtUtil.getOpenidFromToken(token);
            Long storeIdFromToken = jwtUtil.getStoreIdFromToken(token);

            request.setAttribute("userId", userId);
            request.setAttribute("openid", openid);

            if (storeIdFromToken != null) {
                StoreContext.setStoreId(storeIdFromToken);
            }

            log.debug("MallToken OK: userId={}, openid={}, storeId={}", userId, openid, StoreContext.getStoreId());
            return true;
        }

        // ── 4. 小程序 Token 失败，尝试系统后台 Token（管理后台使用）
        if (systemJwtUtil.validateToken(token)) {
            Long userId = systemJwtUtil.getUserIdFromToken(token);

            request.setAttribute("userId", userId);
            request.setAttribute("openid", null);  // 系统用户没有 openid

            log.debug("SystemToken OK (admin access mall): userId={}", userId);
            return true;
        }

        // ── 5. 两种 Token 都无效
        log.warn("Token validation failed for both mall and system token");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\"}");
        return false;
    }

    /**
     * 请求结束后清理 ThreadLocal，防止线程池复用导致数据污染
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        StoreContext.clear();
    }
}
