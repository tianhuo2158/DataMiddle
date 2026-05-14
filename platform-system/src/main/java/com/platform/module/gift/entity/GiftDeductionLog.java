package com.platform.module.gift.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 赠品配额扣减流水
 */
@Data
@TableName("tb_gift_deduction_log")
public class GiftDeductionLog implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联配额分配ID */
    private Long allocId;

    /** 关联出库/订单 */
    private String outboundNo;
    private String orderNo;

    /** 赠品商品 */
    private Long productId;
    private String productName;

    /** 扣减数量 */
    private Integer deductQty;
    private Integer beforeQty;
    private Integer afterQty;

    /**
     * 扣减类型:
     * USE-正常使用
     * RESERVE-预占（待出库）
     * RELEASE-释放（取消订单归还）
     * EXPIRE-过期核销
     */
    private String deductType;

    private String channelTag;
    private String costCenter;
    private String operator;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
