package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 微信小程序手机号授权登录请求
 *
 * @author platform
 * @since 2026-04-29
 */
@Data
@Schema(description = "手机号授权登录请求")
public class PhoneLoginRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * wx.login() 返回的 code，用于换取 openid + session_key
     */
    @Schema(description = "wx.login() 的 code（换取openid）", required = true)
    @NotBlank(message = "登录code不能为空")
    private String code;

    /**
     * getPhoneNumber 事件返回的 code，用于换取手机号
     * 微信基础库 2.21.2+ 使用 code，旧版使用 encryptedData+iv
     */
    @Schema(description = "getPhoneNumber 的 code（换取手机号）", required = true)
    @NotBlank(message = "手机号授权code不能为空")
    private String phoneCode;

    /**
     * 用户昵称（可选，小程序端用户信息授权后传入）
     */
    @Schema(description = "用户昵称（可选）")
    private String nickName;

    /**
     * 用户头像URL（可选）
     */
    @Schema(description = "用户头像URL（可选）")
    private String avatarUrl;

    /**
     * 门店ID（多商家场景：指定归属门店）
     */
    @Schema(description = "门店ID（多商家场景必传）")
    private Long storeId;
}
