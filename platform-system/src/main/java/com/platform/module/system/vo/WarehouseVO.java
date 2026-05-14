package com.platform.module.system.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 仓库信息视图对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "仓库信息视图对象")
public class WarehouseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "仓库类型: 1=成品库 2=原料库")
    private Integer warehouseType;

    @Schema(description = "仓库类型名称")
    private String warehouseTypeName;

    @Schema(description = "所属法人主体ID")
    private Long legalEntityId;

    @Schema(description = "仓库负责人")
    private String manager;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "仓库地址")
    private String address;

    @Schema(description = "状态: 1=启用 0=禁用")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "仓库分类: PHYSICAL=实体仓, VIRTUAL=虚拟仓, FORWARD=前置仓")
    private String warehouseCategory;

    @Schema(description = "仓库分类名称")
    private String warehouseCategoryName;

    @Schema(description = "虚拟仓类型: PRESALE=预售仓, CAMPAIGN=大促仓, FESTIVAL=节日仓, CHANNEL=渠道仓")
    private String virtualType;

    @Schema(description = "虚拟仓类型名称")
    private String virtualTypeName;

    @Schema(description = "纬度")
    private java.math.BigDecimal latitude;

    @Schema(description = "经度")
    private java.math.BigDecimal longitude;

    @Schema(description = "服务半径(km)")
    private Integer serviceRadius;

    @Schema(description = "所属总仓ID")
    private Long parentWarehouseId;

    @Schema(description = "配额上限（虚拟仓）")
    private Integer quotaLimit;

    @Schema(description = "备注")
    private String remark;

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
