package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 销售发货物流轨迹实体类
 *
 * @author platform
 * @since 2026-02-10
 */
@Data
@TableName("tb_sales_delivery_track")
@Schema(description = "销售发货物流轨迹")
public class SalesDeliveryTrack implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "轨迹ID")
    private Long id;

    @Schema(description = "发货单ID")
    private Long deliveryId;

    @Schema(description = "轨迹时间")
    private LocalDateTime trackTime;

    @Schema(description = "轨迹状态")
    private String trackStatus;

    @Schema(description = "当前位置")
    private String trackLocation;

    @Schema(description = "轨迹信息")
    private String trackInfo;

    @Schema(description = "操作员")
    private String operator;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
