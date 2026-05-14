package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拼团订单（拼团记录）
 */
@Data
@TableName("mall_group_order")
public class GroupOrder {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 拼团活动ID */
    private Long groupActivityId;

    /** 拼团号 */
    private String groupNo;

    /** 开团人用户ID */
    private Long openUserId;

    /** 拼团商品ID（关联tb_product） */
    private Long productId;

    /** 拼团价格 */
    private BigDecimal groupPrice;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 需要人数 */
    private Integer requiredSize;

    /** 当前已参团人数 */
    private Integer currentSize;

    /** 状态：FORMING-拼团中 SUCCESS-已成团 FAILED-拼团失败 EXPIRED-已过期 */
    private String status;

    /** 过期时间 */
    private LocalDateTime expireTime;

    /** 成团时间 */
    private LocalDateTime successTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
