package com.platform.module.production.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工序报工实体类
 *
 * @author platform
 * @since 2026-01-08
 */
@Data
@TableName("tb_work_report")
public class WorkReport implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 报工单号 */
    private String reportNo;

    /** 生产工单ID */
    private Long orderId;

    /** 生产工单编号 */
    private String orderNo;

    /** 工序名称 */
    private String processName;

    /** 工序顺序 */
    private Integer processSeq;

    /** 报工数量 */
    private BigDecimal reportQty;

    /** 合格数量 */
    private BigDecimal qualifiedQty;

    /** 不合格数量 */
    private BigDecimal unqualifiedQty;

    /** 单位 */
    private String unit;

    /** 工时(小时) */
    private BigDecimal workHours;

    /** 工人数量 */
    private Integer workerCount;

    /** 操作工人 */
    private String worker;

    /** 报工人 */
    private String reporter;

    /** 报工时间 */
    private LocalDateTime reportTime;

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
