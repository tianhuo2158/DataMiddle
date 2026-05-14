package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 批次追溯记录实体
 *
 * @author platform
 * @since 2026-01-07
 */
@Data
@TableName("inv_batch_trace")
public class BatchTrace {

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
     * 追溯类型: 1-入库 2-出库 3-锁定 4-释放 5-盘点
     */
    private Integer traceType;

    /**
     * 关联单据类型
     */
    private String relatedDocType;

    /**
     * 关联单据号
     */
    private String relatedDocNo;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 操作时间
     */
    private LocalDateTime operationTime;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
