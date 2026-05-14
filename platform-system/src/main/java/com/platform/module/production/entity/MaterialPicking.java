package com.platform.module.production.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 生产领料单实体类
 *
 * @author platform
 * @since 2026-01-08
 */
@Data
@TableName("tb_material_picking")
public class MaterialPicking implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 领料单号 */
    private String pickingNo;

    /** 生产工单ID */
    private Long orderId;

    /** 生产工单编号 */
    private String orderNo;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 法人主体ID */
    private Long legalEntityId;

    /** 状态: 1-待审核 2-已审核 3-已出库 4-已取消 */
    private Integer status;

    /** 领料人 */
    private String picker;

    /** 审核人 */
    private String auditor;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 出库操作人 */
    private String outboundPerson;

    /** 出库时间 */
    private LocalDateTime outboundTime;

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
