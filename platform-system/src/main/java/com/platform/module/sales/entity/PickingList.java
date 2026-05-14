package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拣货单主表
 */
@Data
@TableName("picking_list")
@Schema(description = "拣货单")
public class PickingList implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "拣货单号")
    private String pickingNo;

    @Schema(description = "销售订单ID")
    @TableField("sales_order_id")
    private Long orderId;

    @Schema(description = "销售订单号")
    @TableField("sales_order_no")
    private String orderNo;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "状态: 0-待拣货 1-拣货中 2-已完成 9-已取消")
    private Integer status;

    @Schema(description = "总数量")
    private BigDecimal totalQuantity;

    @Schema(description = "已拣数量")
    private BigDecimal pickedQuantity;

    @Schema(description = "拣货人ID")
    private Long pickerId;

    @Schema(description = "拣货人姓名")
    private String pickerName;

    @Schema(description = "开始拣货时间")
    private LocalDateTime pickingStartTime;

    @Schema(description = "完成拣货时间")
    private LocalDateTime pickingEndTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @Schema(description = "更新人")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
}
