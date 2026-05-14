package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拣货单明细表
 */
@Data
@TableName("picking_list_item")
@Schema(description = "拣货单明细")
public class PickingListItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "拣货单ID")
    private Long pickingListId;

    @Schema(description = "拣货单号")
    private String pickingNo;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "需求数量")
    private BigDecimal requiredQuantity;

    @Schema(description = "已拣数量")
    private BigDecimal pickedQuantity;

    @Schema(description = "库位编码")
    private String locationCode;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "状态: 0-待拣货 1-拣货中 2-已完成")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
