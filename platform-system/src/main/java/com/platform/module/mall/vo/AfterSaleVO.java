package com.platform.module.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 售后VO
 *
 * @author platform
 * @since 2026-02-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "售后信息")
public class AfterSaleVO {

    @Schema(description = "售后ID")
    private Long afterSaleId;

    @Schema(description = "售后单号")
    private String afterSaleNo;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "服务类型")
    private Integer serviceType;

    @Schema(description = "服务类型名称")
    private String serviceTypeName;

    @Schema(description = "服务原因")
    private String serviceReason;

    @Schema(description = "服务状态")
    private Integer serviceStatus;

    @Schema(description = "服务状态名称")
    private String serviceStatusName;

    @Schema(description = "问题描述")
    private String serviceDesc;

    @Schema(description = "凭证图片")
    private List<String> proofImages;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "完成时间")
    private LocalDateTime completeTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
