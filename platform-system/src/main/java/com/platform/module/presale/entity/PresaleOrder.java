package com.platform.module.presale.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("presale_order")
public class PresaleOrder {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String presaleOrderNo;
    private String mainOrderNo;
    private Long presaleActivityId;
    private Long userId;
    private Long productId;
    private String productName;
    private Integer quantity;

    private BigDecimal unitPrice;
    private BigDecimal depositAmount;
    private BigDecimal balanceAmount;
    private BigDecimal totalAmount;
    private BigDecimal depositBonus;

    private Long quotaLockId;
    private Long physicalLockId;

    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String receiverProvince;
    private String receiverCity;

    private String status;

    private LocalDateTime depositPayTime;
    private LocalDateTime balancePayTime;
    private LocalDateTime balanceDeadline;
    private LocalDateTime shipTime;
    private LocalDateTime cancelTime;
    private String cancelReason;
    private String remark;

    @TableLogic
    private Integer isDeleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
