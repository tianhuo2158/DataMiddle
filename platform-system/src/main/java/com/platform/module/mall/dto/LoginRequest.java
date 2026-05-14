package com.platform.module.mall.dto;

import lombok.Data;

/**
 * 登录请求
 */
@Data
public class LoginRequest {
    
    /**
     * 微信登录code（wx.login获取）
     */
    private String code;
    
    /**
     * 用户昵称
     */
    private String nickname;
    
    /**
     * 用户头像
     */
    private String avatarUrl;
    
    /**
     * 性别: 0-未知 1-男 2-女
     */
    private Integer gender;
    
    /**
     * 手机号（可选）
     */
    private String phone;
    
    /**
     * 加密数据（获取手机号时使用）
     */
    private String encryptedData;
    
    /**
     * 加密算法的初始向量
     */
    private String iv;
}
