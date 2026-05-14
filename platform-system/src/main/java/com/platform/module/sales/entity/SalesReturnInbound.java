package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 退货入库记录实体
 *
 * @author system
 * @since 2026-01-17
 */
@Data
@TableName("sales_return_inbound")
public class SalesReturnInbound {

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
     * 退货单号
     */
    private String returnNo;

    /**
     * 入库单号 (格式: RIB+yyyyMMdd+4位序号)
     */
    private String inboundNo;

    /**
     * 入库仓库ID
     */
    private Long warehouseId;

    /**
     * 新批次号（质检合格的退货商品生成新批次）
     */
    private String batchNo;

    /**
     * 原批次号
     */
    private String originalBatchNo;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 入库数量
     */
    private Integer quantity;

    /**
     * 质检结果: 1-合格入库 2-不合格报废 3-待返工
     */
    private Integer qualityStatus;

    /**
     * 处置方式: 1-上架销售 2-报废 3-返工 4-退供应商
     */
    private Integer disposalMethod;

    /**
     * 库存是否已更新: 0-否 1-是
     */
    private Integer stockUpdated;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 备注
     */
    private String remark;
}
