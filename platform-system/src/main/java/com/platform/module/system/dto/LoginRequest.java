package com.platform.module.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录请求DTO
 *
 * @author platform
 * @since 2026-02-13
 */
@Data
@Schema(description = "登录请求")
public class LoginRequest {

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "密码", example = "admin123")
    private String password;
}
