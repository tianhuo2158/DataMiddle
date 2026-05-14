package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 售后记录实体类
 *
 * @author platform
 * @since 2026-02-07
 */
@Data
@TableName("mall_after_sale")
@Schema(description = "售后记录")
public class MallAfterSale implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "售后ID")
    private Long id;

    @Schema(description = "集团编码")
    private String groupCode;

    @Schema(description = "售后单号")
    private String afterSaleNo;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderNo;

    @TableField("member_id")
    @Schema(description = "会员ID")
    private Long userId;

    @Schema(description = "服务类型(1-换货,2-维修,3-补发)")
    private Integer serviceType;

    @Schema(description = "服务原因")
    private String serviceReason;

    @Schema(description = "服务状态(0-待审核,1-审核通过,2-审核拒绝,3-处理中,4-已完成,5-已取消)")
    private Integer serviceStatus;

    @Schema(description = "问题描述")
    private String serviceDesc;

    @Schema(description = "凭证图片(逗号分隔)")
    private String proofImages;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "完成时间")
    private LocalDateTime completeTime;

    @Schema(description = "备注")
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
