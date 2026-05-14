package com.platform.module.system.service;

import com.platform.module.system.dto.LoginRequest;
import com.platform.module.system.vo.LoginResponse;
import com.platform.module.system.vo.UserInfoVO;

/**
 * 认证服务接口
 *
 * @author platform
 * @since 2026-02-13
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应（包含Token）
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户登出
     *
     * @param userId 用户ID
     */
    void logout(Long userId);

    /**
     * 刷新Token
     *
     * @param refreshToken 刷新令牌
     * @return 新的访问令牌
     */
    String refreshToken(String refreshToken);

    /**
     * 获取当前用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoVO getCurrentUserInfo(Long userId);

    /**
     * 修改密码
     *
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 测试登录（仅用于开发环境，跳过密码验证）
     *
     * @param username 用户名
     * @return 登录响应（包含Token）
     */
    LoginResponse generateTokenForTest(String username);
}
