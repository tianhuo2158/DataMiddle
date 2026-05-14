package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 门店实体类
 * 多商家入驻商城：每个门店对应一个独立微信小程序AppID
 */
@Data
@TableName("tb_store")
public class Store {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 门店编码，唯一，如 store_001 */
    private String storeCode;

    /** 门店名称 */
    private String storeName;

    /** 门店类型: SELF-自营  FRANCHISE-加盟 */
    private String storeType;

    // ==================== 小程序配置 ====================

    /** 微信小程序AppID */
    private String appId;

    /** 微信小程序AppSecret（AES加密存储） */
    private String appSecret;

    // ==================== 微信支付配置（服务商模式，分账必需） ====================

    /** 微信支付子商户号 */
    private String subMchId;

    /** 子商户名称 */
    private String subMchName;

    // ==================== 门店基础信息 ====================

    private String contactName;
    private String contactPhone;
    private String province;
    private String city;
    private String district;
    private String address;

    /** Logo图片URL */
    private String logoUrl;

    /** 小程序主题色，如 #FF6B35 */
    private String themeColor;

    // ==================== 运营配置 ====================

    /** 运费规则JSON: {"free_threshold":99,"default_freight":10} */
    private String freightRule;

    /** 积分倍率：1.00 = 1元1积分 */
    private BigDecimal pointsRatio;

    /** 状态: 1-正常 0-停用 */
    private Integer status;

    /** 排序 */
    private Integer sort;

    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
