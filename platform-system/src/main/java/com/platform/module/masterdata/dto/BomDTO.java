package com.platform.module.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * BOM数据传输对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "BOM数据传输对象")
public class BomDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID(更新时必填)")
    private Long id;

    @Schema(description = "BOM编码", required = true, example = "BOM001")
    private String bomCode;

    @Schema(description = "成品商品ID", required = true, example = "1")
    private Long productId;

    @Schema(description = "成品商品编码", required = true, example = "P001")
    private String productCode;

    @Schema(description = "成品商品名称", required = true, example = "成品A")
    private String productName;

    @Schema(description = "BOM版本", example = "V1.0")
    private String version;

    @Schema(description = "状态: 0-停用 1-启用", example = "1")
    private Integer status;

    @Schema(description = "BOM明细列表")
    private List<BomDetailDTO> details;
}
