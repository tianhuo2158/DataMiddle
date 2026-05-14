package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 采购订单审批记录表实体类
 */
@Data
@TableName("purchase_order_approval")
public class PurchaseOrderApproval implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private String orderNo;
    private Integer approvalLevel;
    private String approver;
    private String approvalStatus;
    private String approvalComment;
    private LocalDateTime approvalTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
