package com.platform.module.production.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 生产入库单实体类
 *
 * @author platform
 * @since 2026-01-08
 */
@Data
@TableName("tb_production_inbound")
public class ProductionInbound implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 入库单号 */
    private String inboundNo;

    /** 生产工单ID */
    private Long orderId;

    /** 生产工单编号 */
    private String orderNo;

    /** 成品ID */
    private Long productId;

    /** 成品编码 */
    private String productCode;

    /** 成品名称 */
    private String productName;

    /** 入库数量 */
    private BigDecimal inboundQty;

    /** 合格数量 */
    private BigDecimal qualifiedQty;

    /** 不合格数量 */
    private BigDecimal unqualifiedQty;

    /** 单位 */
    private String unit;

    /** 入库仓库ID */
    private Long warehouseId;

    /** 入库仓库名称 */
    private String warehouseName;

    /** 法人主体ID */
    private Long legalEntityId;

    /** 生成的批次号 */
    private String batchNo;

    /** 生产日期 */
    private LocalDate productionDate;

    /** 过期日期 */
    private LocalDate expiryDate;

    /** 单位成本 */
    private BigDecimal unitCost;

    /** 总成本 */
    private BigDecimal totalCost;

    /** 状态: 1-待审核 2-已入库 3-已取消 */
    private Integer status;

    /** 入库操作人 */
    private String inboundPerson;

    /** 审核人 */
    private String auditor;

    /** 审核时间 */
    private LocalDateTime auditTime;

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
