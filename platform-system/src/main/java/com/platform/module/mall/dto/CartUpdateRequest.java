package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 更新购物车请求
 *
 * @author platform
 * @since 2026-02-08
 */
@Data
@Schema(description = "更新购物车请求")
public class CartUpdateRequest {

    @NotNull(message = "购物车ID不能为空")
    @Schema(description = "购物车ID")
    private Long cartId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    @Schema(description = "商品数量")
    private Integer quantity;
}
