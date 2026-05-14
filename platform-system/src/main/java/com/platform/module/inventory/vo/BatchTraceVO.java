package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 批次追溯视图对象
 *
 * @author platform
 * @since 2026-01-07
 */
@Data
@Schema(description = "批次追溯视图对象")
public class BatchTraceVO {

    @Schema(description = "追溯ID")
    private Long id;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "追溯类型: 1-入库 2-出库 3-锁定 4-释放 5-盘点")
    private Integer traceType;

    @Schema(description = "追溯类型名称")
    private String traceTypeName;

    @Schema(description = "关联单据类型")
    private String relatedDocType;

    @Schema(description = "关联单据号")
    private String relatedDocNo;

    @Schema(description = "数量")
    private BigDecimal quantity;

    @Schema(description = "操作时间")
    private LocalDateTime operationTime;

    @Schema(description = "操作人")
    private String operator;

    @Schema(description = "备注")
    private String remark;
}
