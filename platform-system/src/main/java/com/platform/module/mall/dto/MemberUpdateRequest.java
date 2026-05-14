package com.platform.module.mall.dto;

import lombok.Data;

/**
 * 会员信息更新请求
 */
@Data
public class MemberUpdateRequest {
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像
     */
    private String avatarUrl;
    
    /**
     * 性别: 0-未知 1-男 2-女
     */
    private Integer gender;
    
    /**
     * 手机号
     */
    private String phone;
}
