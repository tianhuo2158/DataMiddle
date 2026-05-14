package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拼团成员记录
 */
@Data
@TableName("mall_group_member")
public class GroupMember {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 拼团订单ID */
    private Long groupOrderId;

    /** 拼团号 */
    private String groupNo;

    /** 参团用户ID */
    private Long userId;

    /** 关联商城订单号 */
    private String orderNo;

    /** 实付金额 */
    private BigDecimal payAmount;

    /** 是否团长：0-团员 1-团长 */
    private Integer isLeader;

    /** 支付状态：0-未支付 1-已支付 */
    private Integer payStatus;

    /** 支付时间 */
    private LocalDateTime payTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
