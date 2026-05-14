package com.platform.module.mall.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 会员信息视图对象
 */
@Data
public class MemberInfoVO {
    
    /**
     * 用户ID
     */
    private Long id;
    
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
     * 性别: 0-未知 1-男 2-女
     */
    private Integer gender;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 会员等级: 1-普通 2-银卡 3-金卡 4-钻卡
     */
    private Integer memberLevel;
    
    /**
     * 会员等级文本
     */
    private String memberLevelText;
    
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
    
    /**
     * 订单总数
     */
    private Integer totalOrders;
    
    /**
     * 消费总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 待支付订单数
     */
    private Long pendingPaymentCount;
    
    /**
     * 待发货订单数
     */
    private Long pendingShipmentCount;
    
    /**
     * 待收货订单数
     */
    private Long pendingReceiptCount;

    // ==================== 余额信息 ====================

    /**
     * 账户余额
     */
    private java.math.BigDecimal currentBalance;

    /**
     * 冻结金额
     */
    private java.math.BigDecimal frozenBalance;

    /**
     * 累计充值总额
     */
    private java.math.BigDecimal totalRecharge;
}
