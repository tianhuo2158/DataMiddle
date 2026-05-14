package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 采购申请明细实体类
 *
 * @author Platform
 * @date 2026-02-05
 */
@Data
@TableName("purchase_requisition_item")
public class PurchaseRequisitionItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申请单ID
     */
    private Long requisitionId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 单位
     */
    private String unit;

    /**
     * 申请数量
     */
    private Integer quantity;

    /**
     * 预估单价
     */
    private BigDecimal estimatedPrice;

    /**
     * 预估金额
     */
    private BigDecimal estimatedAmount;

    /**
     * 需求日期
     */
    private LocalDate requiredDate;

    /**
     * 用途说明
     */
    private String purpose;

    /**
     * 备注
     */
    private String remark;
}
