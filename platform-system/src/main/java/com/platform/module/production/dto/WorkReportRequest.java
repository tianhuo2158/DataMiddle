package com.platform.module.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 工序报工请求DTO
 *
 * @author platform
 * @since 2026-01-10
 */
@Data
@Schema(description = "工序报工请求")
public class WorkReportRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "生产工单ID", required = true)
    @NotNull(message = "生产工单ID不能为空")
    private Long orderId;

    @Schema(description = "工序名称", required = true, example = "裁剪")
    @NotBlank(message = "工序名称不能为空")
    private String processName;

    @Schema(description = "工序顺序", example = "1")
    private Integer processSeq;

    @Schema(description = "报工数量", required = true, example = "100.00")
    @NotNull(message = "报工数量不能为空")
    @Positive(message = "报工数量必须大于0")
    private BigDecimal reportQty;

    @Schema(description = "合格数量", required = true, example = "98.00")
    @NotNull(message = "合格数量不能为空")
    private BigDecimal qualifiedQty;

    @Schema(description = "不合格数量", example = "2.00")
    private BigDecimal unqualifiedQty;

    @Schema(description = "工时(小时)", example = "8.00")
    private BigDecimal workHours;

    @Schema(description = "工人数量", example = "5")
    private Integer workerCount;

    @Schema(description = "操作工人", example = "张三,李四,王五")
    private String worker;

    @Schema(description = "报工人", required = true)
    @NotBlank(message = "报工人不能为空")
    private String reporter;

    @Schema(description = "备注")
    private String remark;
}
