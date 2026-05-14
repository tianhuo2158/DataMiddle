package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 订单确认请求
 *
 * @author platform
 * @since 2026-01-18
 */
@Data
@Schema(description = "订单确认请求")
public class OrderConfirmRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "收货地址ID")
    private Long addressId;

    @Schema(description = "购物车ID列表（从购物车下单）")
    private List<Long> cartIds;

    @Schema(description = "商品ID（立即购买）")
    private Long productId;

    @Schema(description = "购买数量（立即购买）")
    private Integer quantity;

    @Schema(description = "使用积分抵扣数量")
    private Integer usePoints;
}
