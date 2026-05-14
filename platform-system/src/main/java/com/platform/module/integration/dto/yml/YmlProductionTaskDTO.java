package com.platform.module.integration.dto.yml;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 云牧联生产任务DTO
 */
@Data
@Schema(description = "云牧联生产任务DTO")
public class YmlProductionTaskDTO {

    @Schema(description = "中台生产任务号")
    private String platformTaskNo;

    @Schema(description = "成品编码")
    private String productCode;

    @Schema(description = "成品名称")
    private String productName;

    @Schema(description = "生产数量")
    private BigDecimal quantity;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "BOM编码")
    private String bomCode;

    @Schema(description = "BOM版本")
    private String bomVersion;

    @Schema(description = "要求完成时间")
    private LocalDateTime requiredCompleteTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "原料清单")
    private List<YmlProductionMaterialDTO> materials;
}
