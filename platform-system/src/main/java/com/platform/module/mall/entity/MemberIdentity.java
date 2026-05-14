package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会员统一身份识别表
 * 支持跨渠道（手机号/微信/会员卡/设备）同一会员识别与合并
 */
@Data
@TableName("member_identity")
public class MemberIdentity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联会员ID（mall_user.id）
     */
    private Long memberId;

    /**
     * 标识类型：PHONE/WECHAT_OPENID/WECHAT_UNIONID/MEMBER_CARD/DEVICE
     */
    private String identityType;

    /**
     * 标识值（手机号、openId、unionId、会员卡号、设备指纹）
     */
    private String identityValue;

    /**
     * 来源渠道：WECHAT_MP/POS/WEB/APP/TMALL
     */
    private String sourceChannel;

    /**
     * 是否主标识：1-是 0-否
     */
    private Integer isPrimary;

    /**
     * 是否验证：1-已验证 0-未验证
     */
    private Integer isVerified;

    /**
     * 绑定时间
     */
    private LocalDateTime bindTime;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
