package com.platform.module.production.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产领料明细实体类
 *
 * @author platform
 * @since 2026-01-08
 */
@Data
@TableName("tb_material_picking_item")
public class MaterialPickingItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 领料单ID */
    private Long pickingId;

    /** 领料单号 */
    private String pickingNo;

    /** 工单明细ID */
    private Long orderItemId;

    /** 物料ID */
    private Long materialId;

    /** 物料编码 */
    private String materialCode;

    /** 物料名称 */
    private String materialName;

    /** 需求数量 */
    private BigDecimal requiredQty;

    /** 实际领料数量 */
    private BigDecimal actualQty;

    /** 单位 */
    private String unit;

    /** 批次号 */
    private String batchNo;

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
