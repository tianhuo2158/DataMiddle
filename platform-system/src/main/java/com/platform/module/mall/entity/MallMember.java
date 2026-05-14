package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员实体类
 * 表名: mall_user
 */
@Data
@TableName("mall_user")
public class MallMember {
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 门店ID（多商家：同一自然人在不同门店有不同记录）
     * 数据库暂无此列，忽略映射
     */
    @TableField(exist = false)
    private Long storeId;

    /**
     * 微信OpenID（同一用户在不同门店小程序的OpenID不同）
     */
    private String openid;
    
    /**
     * 微信UnionID
     */
    private String unionId;
    
    /**
     * 会话密钥
     */
    private String sessionKey;
    
    // ==================== 用户信息 ====================
    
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

    /**
     * 生日
     */
    private LocalDate birthday;

    /**
     * 会员标签（逗号分隔）
     */
    private String tags;

    // ==================== 会员等级 ====================
    
    /**
     * 会员等级: 1-普通 2-银卡 3-金卡 4-钻卡
     */
    private Integer memberLevel;
    
    /**
     * 总积分
     */
    private Integer totalPoints;
    
    /**
     * 可用积分
     */
    private Integer availablePoints;
    
    /**
     * 已用积分
     */
    private Integer usedPoints;
    
    // ==================== 统计信息 ====================
    
    /**
     * 订单总数
     */
    private Integer totalOrders;
    
    /**
     * 消费总金额
     */
    private BigDecimal totalAmount;
    
    // ==================== 全域会员扩展字段 ====================

    /**
     * 注册渠道: WECHAT-微信小程序 MALL-线上商城 POS-线下门店 SCAN-扫码入会
     */
    private String registerChannel;

    /**
     * 生命周期状态: NEW-新客 GROWING-成长 MATURE-成熟 SLEEP-沉默 LOST-流失
     */
    private String lifeCycleStatus;

    /**
     * 成长值（独立于积分，用于等级维持，不可兑换）
     */
    private Integer growthValue;

    /**
     * 支付宝ID（OneID多渠道身份绑定）
     */
    private String alipayId;

    // ==================== 会员档案基础字段（依据详细版会员档案表头.xlsx） ====================

    /**
     * 会员卡号
     */
    private String cardNo;

    /**
     * 会员姓名（真实姓名）
     */
    private String realName;

    /**
     * 地区
     */
    private String area;

    /**
     * 单位名称
     */
    private String companyName;

    /**
     * 会员性质（个人/企业/VIP等）
     */
    private String memberType;

    /**
     * 微信联系人
     */
    private String wechatContact;

    /**
     * 发卡机构
     */
    private String cardIssuer;

    // ==================== 账户余额 ====================

    /**
     * 充值总额
     */
    private BigDecimal totalRecharge;

    /**
     * 账户当前余额
     */
    private BigDecimal currentBalance;

    // ==================== 年度分品类消费（21~24年 × 精品/冷鲜/肉票及其他/合计） ====================

    /** 21年精品消费 */ private BigDecimal consume2021Premium;
    /** 21年冷鲜消费 */ private BigDecimal consume2021Fresh;
    /** 21年肉票及其他消费 */ private BigDecimal consume2021Other;
    /** 21年消费合计 */ private BigDecimal consume2021Total;

    /** 22年精品消费 */ private BigDecimal consume2022Premium;
    /** 22年冷鲜消费 */ private BigDecimal consume2022Fresh;
    /** 22年肉票及其他消费 */ private BigDecimal consume2022Other;
    /** 22年消费合计 */ private BigDecimal consume2022Total;

    /** 23年精品消费 */ private BigDecimal consume2023Premium;
    /** 23年冷鲜消费 */ private BigDecimal consume2023Fresh;
    /** 23年肉票及其他消费 */ private BigDecimal consume2023Other;
    /** 23年消费合计 */ private BigDecimal consume2023Total;

    /** 24年精品消费 */ private BigDecimal consume2024Premium;
    /** 24年冷鲜消费 */ private BigDecimal consume2024Fresh;
    /** 24年肉票及其他消费 */ private BigDecimal consume2024Other;
    /** 24年消费合计 */ private BigDecimal consume2024Total;

    // ==================== 年度维系记录 ====================

    /** 21年维系记录 */ private String maintainRecord2021;
    /** 22年维系记录 */ private String maintainRecord2022;
    /** 23年维系记录 */ private String maintainRecord2023;
    /** 25年维系记录 */ private String maintainRecord2025;

    // ==================== 业务运营字段 ====================

    /**
     * 最近消费机构
     */
    private String latestConsumeOrg;

    /**
     * 其他信息
     */
    private String otherInfo;

    /**
     * 23年冬至/春节维系内容
     */
    private String maintain2023Winter;

    /**
     * 23年春节消费预测金额
     */
    private BigDecimal forecast2023Spring;

    /**
     * 收件地址
     */
    private String deliveryAddress;

    /**
     * 2023冬至/春节联系结果
     */
    private String contactResult2023;

    /**
     * 24年春节维系内容
     */
    private String maintain2024Spring;

    /**
     * 24年春节消费预测金额
     */
    private BigDecimal forecast2024Spring;

    // ==================== 联系与开票信息 ====================

    /**
     * 邮箱
     */
    private String email;

    /** 开票信息1（公司名/税号等） */ private String invoiceInfo1;
    /** 开票信息2 */ private String invoiceInfo2;
    /** 开票信息3 */ private String invoiceInfo3;
    /** 开票信息4 */ private String invoiceInfo4;

    // ==================== 备用地址 ====================

    /** 备用地址1 */ private String extAddress1;
    /** 备用地址2 */ private String extAddress2;
    /** 备用地址3 */ private String extAddress3;
    /** 备用地址4 */ private String extAddress4;

    // ==================== 状态 ====================

    /**
     * 状态: 1-正常 0-禁用
     */
    private Integer status;
    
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
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 是否删除: 0-否 1-是
     */
    @TableLogic
    private Integer isDeleted;
}
