package com.platform.module.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * BOM明细视图对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "BOM明细视图对象")
public class BomDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "BOM主表ID")
    private Long bomId;

    @Schema(description = "BOM编码")
    private String bomCode;

    @Schema(description = "原料商品ID")
    private Long materialId;

    @Schema(description = "原料商品编码")
    private String materialCode;

    @Schema(description = "原料商品名称")
    private String materialName;

    @Schema(description = "原料类型")
    private Integer materialType;

    @Schema(description = "原料类型名称")
    private String materialTypeName;

    @Schema(description = "用量")
    private BigDecimal quantity;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "损耗率(%)")
    private BigDecimal lossRate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
