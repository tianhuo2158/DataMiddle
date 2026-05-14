package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 收货地址实体类
 * 表名: mall_address
 */
@Data
@TableName("mall_address")
public class MallMemberAddress {
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID（会员ID）
     */
    private Long userId;
    
    /**
     * 微信OpenID
     */
    private String openid;
    
    // ==================== 地址信息 ====================
    
    /**
     * 收货人
     */
    private String receiverName;
    
    /**
     * 联系电话
     */
    private String receiverPhone;
    
    /**
     * 省
     */
    private String province;
    
    /**
     * 市
     */
    private String city;
    
    /**
     * 区
     */
    private String district;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 是否默认地址: 0-否 1-是
     */
    private Boolean isDefault;
    
    // ==================== 审计字段 ====================
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 是否删除: 0-否 1-是
     */
    @TableLogic
    private Integer isDeleted;
}
