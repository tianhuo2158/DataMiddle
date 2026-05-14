package com.platform.module.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 生产入库请求DTO
 *
 * @author platform
 * @since 2026-01-10
 */
@Data
@Schema(description = "生产入库请求")
public class ProductionInboundRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "生产工单ID", required = true)
    @NotNull(message = "生产工单ID不能为空")
    private Long orderId;

    @Schema(description = "入库数量", required = true, example = "100.00")
    @NotNull(message = "入库数量不能为空")
    @Positive(message = "入库数量必须大于0")
    private BigDecimal inboundQty;

    @Schema(description = "合格数量", required = true, example = "95.00")
    @NotNull(message = "合格数量不能为空")
    private BigDecimal qualifiedQty;

    @Schema(description = "不合格数量", example = "5.00")
    private BigDecimal unqualifiedQty;

    @Schema(description = "入库仓库ID", required = true)
    @NotNull(message = "入库仓库ID不能为空")
    private Long warehouseId;

    @Schema(description = "生产日期", required = true, example = "2026-01-10")
    @NotNull(message = "生产日期不能为空")
    private LocalDate productionDate;

    @Schema(description = "过期日期", example = "2027-01-10")
    private LocalDate expiryDate;

    @Schema(description = "入库操作人", required = true)
    @NotNull(message = "入库操作人不能为空")
    private String inboundPerson;

    @Schema(description = "备注")
    private String remark;
}
