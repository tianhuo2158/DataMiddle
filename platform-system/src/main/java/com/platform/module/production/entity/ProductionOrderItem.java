package com.platform.module.production.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产工单明细表实体类(BOM展开后的物料需求)
 *
 * @author platform
 * @since 2026-01-08
 */
@Data
@TableName("tb_production_order_item")
public class ProductionOrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 工单ID */
    private Long orderId;

    /** 工单编号 */
    private String orderNo;

    /** 原料商品ID */
    private Long materialId;

    /** 原料商品编码 */
    private String materialCode;

    /** 原料商品名称 */
    private String materialName;

    /** 物料类型: 1-原料 2-半成品 4-耗材 */
    private Integer materialType;

    /** 需求数量(含损耗) */
    private BigDecimal requiredQty;

    /** 已领料数量 */
    private BigDecimal pickedQty;

    /** 损耗率(%) */
    private BigDecimal lossRate;

    /** 单位 */
    private String unit;

    /** 单位成本 */
    private BigDecimal unitCost;

    /** 物料总成本 */
    private BigDecimal totalCost;

    /** 领料状态: 0-未领料 1-部分领料 2-已领料 */
    private Integer pickStatus;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer isDeleted;
}
