package com.platform.module.integration.dto.yml;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 云牧联原料耗用DTO
 */
@Data
@Schema(description = "云牧联原料耗用DTO")
public class YmlMaterialConsumptionDTO {

    @Schema(description = "原料编码")
    private String materialCode;

    @Schema(description = "原料名称")
    private String materialName;

    @Schema(description = "实际耗用数量")
    private BigDecimal actualQty;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "备注")
    private String remark;
}
