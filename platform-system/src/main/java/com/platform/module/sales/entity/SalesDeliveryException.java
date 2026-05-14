package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 销售发货异常实体类
 *
 * @author platform
 * @since 2026-02-10
 */
@Data
@TableName("tb_sales_delivery_exception")
@Schema(description = "销售发货异常")
public class SalesDeliveryException implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "异常ID")
    private Long id;

    @Schema(description = "发货单ID")
    private Long deliveryId;

    @Schema(description = "异常类型：DELAY/REFUSED/LOST/DAMAGED/ADDRESS_ERROR/OTHER")
    private String exceptionType;

    @Schema(description = "异常时间")
    private LocalDateTime exceptionTime;

    @Schema(description = "异常描述")
    private String exceptionDesc;

    @Schema(description = "异常图片")
    private String exceptionImage;

    @Schema(description = "处理状态：PENDING/HANDLED")
    private String handleStatus;

    @Schema(description = "处理人")
    private String handleUser;

    @Schema(description = "处理时间")
    private LocalDateTime handleTime;

    @Schema(description = "处理结果")
    private String handleResult;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
