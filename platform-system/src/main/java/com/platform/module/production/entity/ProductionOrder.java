package com.platform.module.production.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产工单主表实体类
 *
 * @author platform
 * @since 2026-01-08
 */
@Data
@TableName("tb_production_order")
public class ProductionOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 工单编号 */
    private String orderNo;

    /** 工单类型: 1-成品生产 2-半成品生产 3-组装加工 */
    private Integer orderType;

    /** 成品商品ID */
    private Long productId;

    /** 成品商品编码 */
    private String productCode;

    /** 成品商品名称 */
    private String productName;

    /** BOM ID */
    private Long bomId;

    /** BOM编码 */
    private String bomCode;

    /** 计划生产数量 */
    private BigDecimal planQty;

    /** 实际生产数量 */
    private BigDecimal actualQty;

    /** 合格数量 */
    private BigDecimal qualifiedQty;

    /** 不合格数量 */
    private BigDecimal unqualifiedQty;

    /** 单位 */
    private String unit;

    /** 生产仓库ID */
    private Long warehouseId;

    /** 生产仓库名称 */
    private String warehouseName;

    /** 法人主体ID */
    private Long legalEntityId;

    /** 计划开始时间 */
    private LocalDateTime planStartTime;

    /** 计划完成时间 */
    private LocalDateTime planEndTime;

    /** 实际开始时间 */
    private LocalDateTime actualStartTime;

    /** 实际完成时间 */
    private LocalDateTime actualEndTime;

    /** 状态: 1-待审核 2-待生产 3-生产中 4-已完成 5-已取消 */
    private Integer status;

    /** 创建人 */
    private String createPerson;

    /** 审核人 */
    private String auditPerson;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 开始生产操作人 */
    private String startPerson;

    /** 完成操作人 */
    private String finishPerson;

    /** 原料成本 */
    private BigDecimal materialCost;

    /** 加工费成本 */
    private BigDecimal processingCost;

    /** 其他成本 */
    private BigDecimal otherCost;

    /** 总成本 */
    private BigDecimal totalCost;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 0-未删除 1-已删除 */
    @TableLogic
    private Integer isDeleted;
}
