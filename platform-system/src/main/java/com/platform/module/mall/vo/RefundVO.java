package com.platform.module.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 退款VO
 *
 * @author platform
 * @since 2026-02-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "退款信息")
public class RefundVO {

    @Schema(description = "退款ID")
    private Long refundId;

    @Schema(description = "退款单号")
    private String refundNo;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "退款类型")
    private Integer refundType;

    @Schema(description = "退款类型名称")
    private String refundTypeName;

    @Schema(description = "退款原因")
    private String refundReason;

    @Schema(description = "退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "退款状态")
    private Integer refundStatus;

    @Schema(description = "退款状态名称")
    private String refundStatusName;

    @Schema(description = "退款说明")
    private String refundDesc;

    @Schema(description = "凭证图片")
    private List<String> proofImages;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "退款完成时间")
    private LocalDateTime refundTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "退款商品明细")
    private List<RefundItemVO> items;
}
