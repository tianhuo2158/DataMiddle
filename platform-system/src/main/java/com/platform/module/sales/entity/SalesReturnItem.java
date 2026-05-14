package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售退货明细实体
 *
 * @author system
 * @since 2026-01-17
 */
@Data
@TableName("sales_return_item")
public class SalesReturnItem {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 退货单ID
     */
    private Long returnId;

    /**
     * 原订单明细ID
     */
    private Long orderItemId;

    /**
     * 原出库单明细ID
     */
    private Long deliveryItemId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 商品名称（冗余）
     */
    private String productName;

    /**
     * 商品规格
     */
    private String productSpec;

    /**
     * 单位
     */
    private String unit;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 退货数量
     */
    private Integer quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 金额 (数量 * 单价)
     */
    private BigDecimal amount;

    /**
     * 明细退货原因
     */
    private String reason;

    /**
     * 原因分类: 1-质量问题 2-规格错误 3-数量错误 4-破损 5-其他
     */
    private Integer reasonType;

    /**
     * 质量状态: 1-合格可再销售 2-不合格需报废 3-可返工
     */
    private Integer qualityStatus;

    /**
     * 质量备注
     */
    private String qualityRemark;

    /**
     * 已入库数量
     */
    private Integer inboundQuantity;

    /**
     * 入库时间
     */
    private LocalDateTime inboundTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
