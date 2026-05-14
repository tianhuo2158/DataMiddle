package com.platform.module.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * BOM明细数据传输对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "BOM明细数据传输对象")
public class BomDetailDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID(更新时必填)")
    private Long id;

    @Schema(description = "原料商品ID", required = true, example = "2")
    private Long materialId;

    @Schema(description = "原料商品编码", required = true, example = "M001")
    private String materialCode;

    @Schema(description = "原料商品名称", required = true, example = "原料A")
    private String materialName;

    @Schema(description = "原料类型: 1-原料 2-半成品 4-耗材", required = true, example = "1")
    private Integer materialType;

    @Schema(description = "用量", required = true, example = "2.5")
    private BigDecimal quantity;

    @Schema(description = "单位", required = true, example = "公斤")
    private String unit;

    @Schema(description = "损耗率(%)", example = "5.0")
    private BigDecimal lossRate;

    @Schema(description = "备注")
    private String remark;
}
