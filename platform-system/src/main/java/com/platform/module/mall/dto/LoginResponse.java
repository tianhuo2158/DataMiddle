package com.platform.module.mall.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 登录响应
 */
@Data
public class LoginResponse {
    
    /**
     * 访问令牌
     */
    private String token;
    
    /**
     * 刷新令牌
     */
    private String refreshToken;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * openid
     */
    private String openid;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像
     */
    private String avatarUrl;
    
    /**
     * 会员等级: 1-普通 2-银卡 3-金卡 4-钻卡
     */
    private Integer memberLevel;
    
    /**
     * 可用积分
     */
    private Integer availablePoints;
    
    /**
     * 消费总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 是否新用户
     */
    private Boolean isNewUser;
}
