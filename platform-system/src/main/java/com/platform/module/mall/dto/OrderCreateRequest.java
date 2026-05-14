package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 订单创建请求
 *
 * @author platform
 * @since 2026-01-18
 */
@Data
@Schema(description = "订单创建请求")
public class OrderCreateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "收货地址ID", required = true)
    @NotNull(message = "收货地址不能为空")
    private Long addressId;

    @Schema(description = "购物车ID列表（从购物车下单）")
    private List<Long> cartIds;

    @Schema(description = "商品ID（立即购买）")
    private Long productId;

    @Schema(description = "购买数量（立即购买）")
    private Integer quantity;

    @Schema(description = "买家留言")
    private String buyerMessage;

    @Schema(description = "使用积分抵扣数量")
    private Integer usePoints;
}
