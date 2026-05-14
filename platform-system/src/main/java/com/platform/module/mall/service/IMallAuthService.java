package com.platform.module.mall.service;

import com.platform.module.mall.dto.PhoneLoginRequest;
import com.platform.module.mall.dto.WxLoginRequest;
import com.platform.module.mall.dto.WxLoginResponse;

/**
 * 小程序认证服务接口
 *
 * @author platform
 * @since 2026-01-18
 */
public interface IMallAuthService {
    
    /**
     * 微信小程序登录
     * 
     * @param request 登录请求（包含code、用户信息等）
     * @return 登录响应（包含token、用户信息等）
     */
    WxLoginResponse wxLogin(WxLoginRequest request);

    /**
     * 微信手机号授权登录（正式登录）
     * 用户点击"手机号快速注册/登录"按钮后调用此接口
     *
     * @param request 请求（包含wx.login()的code和getPhoneNumber的phoneCode）
     * @return 登录响应（包含token、手机号、用户信息等）
     */
    WxLoginResponse phoneLogin(PhoneLoginRequest request);
    
    /**
     * 刷新token
     * 
     * @param refreshToken 刷新token
     * @return 新的登录响应
     */
    WxLoginResponse refreshToken(String refreshToken);
    
    /**
     * 退出登录
     * 
     * @param token JWT token
     */
    void logout(String token);

    /**
     * 开发测试登录（直接用userId生成token，仅开发环境使用）
     *
     * @param userId 用户ID（如不存在则自动创建测试会员）
     * @return 登录响应
     */
    WxLoginResponse devLogin(Long userId);
}
