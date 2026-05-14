package com.platform.module.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * BOM视图对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "BOM视图对象")
public class BomVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "BOM编码")
    private String bomCode;

    @Schema(description = "成品商品ID")
    private Long productId;

    @Schema(description = "成品商品编码")
    private String productCode;

    @Schema(description = "成品商品名称")
    private String productName;

    @Schema(description = "BOM版本")
    private String version;

    @Schema(description = "状态: 0-停用 1-启用")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "BOM明细列表")
    private List<BomDetailVO> details;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;
}
