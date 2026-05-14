package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售异常商品明细实体
 *
 * @author Platform
 * @date 2026-02-05
 */
@Data
@TableName("sales_exception_item")
public class SalesExceptionItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 异常单ID
     */
    private Long exceptionId;

    /**
     * 发货明细ID
     */
    private Long deliveryItemId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 发货数量
     */
    private BigDecimal deliveryQty;

    /**
     * 异常数量
     */
    private BigDecimal exceptionQty;

    /**
     * 异常描述
     */
    private String exceptionDesc;

    /**
     * 异常照片（多张，逗号分隔）
     */
    private String exceptionImages;

    /**
     * 处理数量
     */
    private BigDecimal handleQty;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
