package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动规则表（满减/满赠/折扣阶梯规则）
 */
@Data
@TableName("mall_activity_rule")
public class ActivityRule {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 规则类型：FULL_REDUCE-满减 FULL_DISCOUNT-满折 FULL_GIFT-满赠 LADDER-阶梯 */
    private String ruleType;

    /** 满足条件（金额或数量） */
    private BigDecimal conditionValue;

    /** 条件类型：AMOUNT-金额 QUANTITY-数量 */
    private String conditionType;

    /** 优惠值（减免金额/折扣率） */
    private BigDecimal discountValue;

    /** 赠品商品ID（满赠时使用） */
    private Long giftProductId;

    /** 赠品数量 */
    private Integer giftQuantity;

    /** 赠品名称（冗余） */
    private String giftProductName;

    /** 是否可叠加：0-不叠加 1-叠加 */
    private Integer stackable;

    /** 规则描述（前端展示文案） */
    private String description;

    /** 排序（同活动多规则时，按此排序） */
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
