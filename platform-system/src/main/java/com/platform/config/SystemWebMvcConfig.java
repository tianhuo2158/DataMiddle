package com.platform.config;

import com.platform.module.system.interceptor.SystemAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 系统后台 - Web MVC 配置
 * 
 * @author platform
 * @since 2026-02-13
 */
@Configuration
@RequiredArgsConstructor
public class SystemWebMvcConfig implements WebMvcConfigurer {
    
    private final SystemAuthInterceptor systemAuthInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(systemAuthInterceptor)
                // 需要认证的接口路径
                .addPathPatterns(
                        "/system/**"            // 所有系统管理接口
                )
                // 排除不需要认证的接口
                .excludePathPatterns(
                        "/system/auth/login",    // 登录接口
                        "/system/auth/captcha",  // 验证码
                        "/system/auth/refresh",  // Token刷新
                        "/test/**",             // 测试接口
                        "/doc.html",            // Swagger文档
                        "/swagger-ui/**",       // Swagger UI
                        "/v3/api-docs/**",      // API文档
                        "/system/warehouse/**"  // 仓库管理（验收测试公开）
                );
    }
}
