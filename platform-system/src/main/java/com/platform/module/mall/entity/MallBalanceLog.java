package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员余额流水实体类
 * 表名: mall_balance_log
 */
@Data
@TableName("mall_balance_log")
public class MallBalanceLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会员ID */
    private Long userId;

    /**
     * 流水类型:
     * RECHARGE    - 充值（人工/微信支付）
     * CONSUME     - 消费（订单支付）
     * REFUND      - 退款（订单退款）
     * ADMIN_ADD   - 管理员充值
     * ADMIN_DEDUCT- 管理员扣款
     * FREEZE      - 冻结
     * UNFREEZE    - 解冻
     */
    private String type;

    /** 变动金额（正数增加，负数减少）*/
    private BigDecimal amount;

    /** 变动前余额 */
    private BigDecimal beforeBalance;

    /** 变动后余额 */
    private BigDecimal afterBalance;

    /** 关联单号（充值单号/订单号等）*/
    private String refNo;

    /** 备注 */
    private String remark;

    /** 状态: SUCCESS-成功 PENDING-处理中 FAILED-失败 */
    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
