package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 微信小程序登录请求
 *
 * @author platform
 * @since 2026-01-18
 */
@Data
@Schema(description = "微信小程序登录请求")
public class WxLoginRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "微信登录凭证code", example = "0b1234567890abcdef", required = true)
    @NotBlank(message = "登录凭证不能为空")
    private String code;

    @Schema(description = "用户昵称", example = "微信用户")
    private String nickName;

    @Schema(description = "用户头像URL")
    private String avatarUrl;

    /**
     * 门店ID（多商家场景：指定归属门店，小程序端从 globalData.storeId 获取后传入）
     */
    @Schema(description = "门店ID（多商家场景必传）")
    private Long storeId;
}
