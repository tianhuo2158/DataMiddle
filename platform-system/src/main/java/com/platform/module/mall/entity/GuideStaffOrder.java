package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 导购员代客下单记录表
 */
@Data
@TableName("mall_guide_staff_order")
public class GuideStaffOrder {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 导购员ID */
    private Long staffId;

    /** 导购员姓名（冗余） */
    private String staffName;

    /** 关联订单号 */
    private String orderNo;

    /** 顾客用户ID */
    private Long userId;

    /** 订单金额（冗余） */
    private BigDecimal orderAmount;

    /** 佣金金额（预留） */
    private BigDecimal commission;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
