package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 送礼订单表
 * 记录 A 用户购买礼物后生成的礼物令牌，待 B 用户填写地址后发货
 */
@Data
@TableName("mall_gift_order")
public class GiftOrder {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 礼物订单号 */
    private String giftOrderNo;

    /** 送礼人用户ID */
    private Long senderId;

    /** 收礼人用户ID（B填完地址后更新） */
    private Long receiverId;

    /** 关联的商城订单号 */
    private String orderNo;

    /** 礼物令牌（唯一，用于分享链接） */
    private String giftToken;

    /** 商品ID */
    private Long productId;

    /** 商品名称（冗余） */
    private String productName;

    /** 商品图片（冗余） */
    private String productImage;

    /** 数量 */
    private Integer quantity;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 礼物留言 */
    private String giftMessage;

    /** 状态：PENDING_PAY-待付款 PENDING_ADDRESS-待填地址 PROCESSING-处理中 SHIPPED-已发货 COMPLETED-已完成 EXPIRED-已过期 */
    private String status;

    /** 收件人姓名 */
    private String receiverName;

    /** 收件人手机 */
    private String receiverPhone;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区县 */
    private String district;

    /** 详细地址 */
    private String address;

    /** 令牌过期时间（默认7天） */
    private LocalDateTime tokenExpireTime;

    /** 地址提交时间 */
    private LocalDateTime addressSubmitTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
