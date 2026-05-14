package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商城订单主表
 */
@Data
@TableName("mall_order")
public class MallOrder {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 订单号
     */
    private String orderNo;

    // ==================== 门店信息（多商家） ====================

    /**
     * 门店ID
     */
    private Long storeId;

    /**
     * 门店名称（冗余）
     */
    private String storeName;

    /**
     * 该门店小程序的OpenID
     */
    private String openid;

    /**
     * 微信UnionID（跨店识别同一用户）
     */
    private String unionId;

    // ==================== 支付信息（服务商模式） ====================

    /**
     * 微信支付交易号
     */
    private String transactionId;

    /**
     * 子商户号（分账必需）
     */
    private String subMchId;

    // ==================== 分账信息 ====================

    /**
     * 分账状态: PENDING/PROCESSING/FINISHED/FAILED
     */
    private String splitStatus;

    /**
     * 门店实得金额
     */
    private java.math.BigDecimal splitAmount;

    /**
     * 平台服务费
     */
    private java.math.BigDecimal platformFee;

    /**
     * 平台服务费率快照
     */
    private java.math.BigDecimal platformFeeRate;

    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 下单时会员等级
     */
    private String userLevelCode;
    
    // ==================== 金额相关 ====================
    
    /**
     * 商品总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 会员折扣金额
     */
    private BigDecimal memberDiscount;
    
    /**
     * 优惠券抵扣金额
     */
    private BigDecimal couponDiscount;
    
    /**
     * 积分抵扣金额
     */
    private BigDecimal pointsDiscount;
    
    /**
     * 运费
     */
    private BigDecimal freightAmount;
    
    /**
     * 应付金额
     */
    private BigDecimal payAmount;
    
    // ==================== 优惠信息 ====================
    
    /**
     * 使用的优惠券ID
     */
    private Long couponId;
    
    /**
     * 用户优惠券ID
     */
    private Long userCouponId;
    
    /**
     * 使用的积分数
     */
    private Integer usePoints;
    
    // ==================== 积分奖励 ====================
    
    /**
     * 奖励积分数
     */
    private Integer rewardPoints;
    
    /**
     * 积分倍率
     */
    private BigDecimal pointsRatio;
    
    // ==================== 状态相关 ====================
    
    /**
     * 订单状态
     */
    private String status;
    
    /**
     * 支付状态(0-未支付 1-已支付)
     */
    private Integer payStatus;
    
    /**
     * 支付时间
     */
    private LocalDateTime payTime;
    
    // ==================== 收货地址 ====================
    
    /**
     * 收货人姓名
     */
    private String receiverName;
    
    /**
     * 收货人电话
     */
    private String receiverPhone;
    
    /**
     * 收货人省份
     */
    private String receiverProvince;
    
    /**
     * 收货人城市
     */
    private String receiverCity;
    
    /**
     * 收货人区域
     */
    private String receiverDistrict;
    
    /**
     * 详细地址
     */
    private String receiverAddress;
    
    // ==================== 物流信息 ====================

    /**
     * 物流公司
     */
    private String logisticsCompany;

    /**
     * 物流单号
     */
    private String logisticsNo;

    // ==================== 秒杀关联 ====================

    /**
     * 秒杀活动ID（非秒杀订单为null）
     */
    private Long seckillActivityId;

    /**
     * 秒杀活动商品ID（activity_product.id）
     */
    private Long seckillProductId;

    // ==================== 其他 ====================
    
    /**
     * 订单备注
     */
    private String remark;
    
    /**
     * 取消原因
     */
    private String cancelReason;
    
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
     * 订单明细（非数据库字段，查询时填充）
     */
    @TableField(exist = false)
    private List<MallOrderItem> orderItems;
}
