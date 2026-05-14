package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 批次信息实体
 *
 * @author platform
 * @since 2026-01-07
 */
@Data
@TableName("inv_batch_info")
public class BatchInfo {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 法人主体ID
     */
    private Long legalEntityId;

    /**
     * 入库数量
     */
    private BigDecimal inboundQty;

    /**
     * 可用数量
     */
    private BigDecimal availableQty;

    /**
     * 锁定数量
     */
    private BigDecimal lockedQty;

    /**
     * 已出库数量
     */
    private BigDecimal outboundQty;

    /**
     * 入库日期
     */
    private LocalDateTime inboundDate;

    /**
     * 生产日期
     */
    private LocalDate productionDate;

    /**
     * 过期日期
     */
    private LocalDate expiryDate;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 采购订单号
     */
    private String purchaseOrderNo;

    /**
     * 单位成本
     */
    private BigDecimal unitCost;

    /**
     * 状态: 1-正常 2-锁定 3-过期
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
