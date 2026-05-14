package com.platform.module.integration.dto.yml;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 云牧联生产入库单DTO
 */
@Data
@Schema(description = "云牧联生产入库单DTO")
public class YmlProductionInboundDTO {

    @Schema(description = "云牧联入库单号")
    private String ymlInboundNo;

    @Schema(description = "中台生产任务号")
    private String platformTaskNo;

    @Schema(description = "成品编码")
    private String productCode;

    @Schema(description = "成品名称")
    private String productName;

    @Schema(description = "生产数量")
    private BigDecimal productionQty;

    @Schema(description = "合格数量")
    private BigDecimal qualifiedQty;

    @Schema(description = "不合格数量")
    private BigDecimal unqualifiedQty;

    @Schema(description = "加工费")
    private BigDecimal processingFee;

    @Schema(description = "完成时间")
    private LocalDateTime completeTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "原料耗用清单")
    private List<YmlMaterialConsumptionDTO> materials;
}
