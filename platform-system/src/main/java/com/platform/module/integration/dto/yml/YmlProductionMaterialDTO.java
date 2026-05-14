package com.platform.module.integration.dto.yml;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 云牧联生产原料DTO
 */
@Data
@Schema(description = "云牧联生产原料DTO")
public class YmlProductionMaterialDTO {

    @Schema(description = "原料编码")
    private String materialCode;

    @Schema(description = "原料名称")
    private String materialName;

    @Schema(description = "原料类型(1-原料 2-半成品 4-耗材)")
    private Integer materialType;

    @Schema(description = "需求数量")
    private BigDecimal quantity;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "损耗率(%)")
    private BigDecimal lossRate;

    @Schema(description = "备注")
    private String remark;
}
