package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单详情VO
 *
 * @author platform
 * @since 2026-01-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单详情VO")
public class OrderDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单状态：1-待支付 2-待发货 3-待收货 4-已完成 5-已取消")
    private Integer orderStatus;

    @Schema(description = "订单状态文本")
    private String orderStatusName;

    @Schema(description = "支付状态")
    private Integer paymentStatus;

    @Schema(description = "商品总金额")
    private BigDecimal totalAmount;

    @Schema(description = "运费")
    private BigDecimal freight;

    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    @Schema(description = "积分抵扣金额")
    private BigDecimal pointsAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "使用积分")
    private Integer usePoints;

    @Schema(description = "获得积分")
    private Integer earnPoints;

    @Schema(description = "收货人姓名")
    private String receiverName;

    @Schema(description = "收货人电话")
    private String receiverPhone;

    @Schema(description = "收货地址")
    private String receiverAddress;

    @Schema(description = "买家留言")
    private String buyerMessage;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "发货时间")
    private LocalDateTime shipTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;
}
