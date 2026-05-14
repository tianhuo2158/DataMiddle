package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 导购员实体类
 */
@Data
@TableName("mall_guide_staff")
public class GuideStaff {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 导购员姓名 */
    private String name;

    /** 导购员昵称（分享链接时显示给顾客） */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 微信openid（可选，用于小程序消息通知） */
    private String openid;

    /** 所属门店ID */
    private Long storeId;

    /** 所属门店名称（冗余） */
    private String storeName;

    /** 状态：1-启用 0-禁用 */
    private Integer status;

    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
