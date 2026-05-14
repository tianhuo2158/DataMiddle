package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单确认视图对象
 *
 * @author platform
 * @since 2026-01-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单确认信息")
public class OrderConfirmVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品列表")
    private List<CartVO> items;

    @Schema(description = "默认收货地址")
    private AddressVO address;

    @Schema(description = "商品总金额")
    private BigDecimal totalAmount;

    @Schema(description = "运费")
    private BigDecimal freight;

    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    @Schema(description = "可用积分")
    private Integer availablePoints;

    @Schema(description = "积分抵扣金额（100积分=1元）")
    private BigDecimal pointsAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;
}
