package com.platform.module.system.controller;

import com.platform.common.result.Result;
import com.platform.module.system.service.AuthService;
import com.platform.module.system.vo.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 测试认证接口（仅用于开发测试环境）
 * 
 * ⚠️ 警告：此Controller跳过密码验证，仅用于开发环境快速测试！
 * 生产环境必须禁用或删除此Controller！
 * 
 * @author platform
 * @since 2026-02-15
 */
@Tag(name = "测试认证（仅开发环境）", description = "提供快速登录接口，跳过密码验证")
@RestController
@RequestMapping("/test/auth")
@RequiredArgsConstructor
public class TestAuthController {

    private final AuthService authService;

    @Operation(summary = "快速登录（无需密码）", description = "跳过密码验证，直接生成Token。仅用于开发测试！")
    @GetMapping("/quick-login")
    public Result<LoginResponse> quickLogin(
            @RequestParam(defaultValue = "admin") String username
    ) {
        LoginResponse response = authService.generateTokenForTest(username);
        return Result.success("测试登录成功", response);
    }

    @Operation(summary = "测试说明", description = "返回测试接口的使用说明")
    @GetMapping("/info")
    public Result<String> info() {
        String info = """
                # 测试认证接口说明
                
                ## ⚠️ 警告
                此接口仅用于开发环境，生产环境必须禁用！
                
                ## 使用方法
                
                ### 1. 快速登录
                GET /test/auth/quick-login?username=admin
                
                返回：
                {
                  "code": 200,
                  "message": "测试登录成功",
                  "data": {
                    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                    "refreshToken": "...",
                    "userId": 1,
                    "username": "admin",
                    "realName": "超级管理员"
                  }
                }
                
                ### 2. 在浏览器中使用
                1. 访问：http://localhost:8080/api/test/auth/quick-login?username=admin
                2. 复制返回的accessToken
                3. 打开浏览器开发者工具（F12）
                4. 在Console中执行：
                   localStorage.setItem('token', 'YOUR_ACCESS_TOKEN')
                5. 刷新页面，即可访问需要认证的接口
                
                ### 3. 可用的测试账号
                - admin（超级管理员）
                - test（测试用户，如果存在）
                
                ### 4. 配置说明
                此接口在SystemWebMvcConfig中已排除认证：
                .excludePathPatterns("/test/**")
                
                ## 注意事项
                - 仅用于开发测试
                - 生产环境必须禁用或删除
                - 不要在公网暴露此接口
                """;
        return Result.success("测试接口说明", info);
    }
}
