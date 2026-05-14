package com.platform.module.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 仓库信息数据传输对象
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "仓库信息数据传输对象")
public class WarehouseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID(更新时必填)")
    private Long id;

    @Schema(description = "仓库编码", required = true, example = "WH001")
    private String warehouseCode;

    @Schema(description = "仓库名称", required = true, example = "北京原料仓")
    private String warehouseName;

    @Schema(description = "仓库类型: 1=成品库 2=原料库", required = true, example = "1")
    private Integer warehouseType;

    @Schema(description = "所属法人主体ID", example = "1")
    private Long legalEntityId;

    @Schema(description = "仓库负责人", example = "张三")
    private String manager;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "仓库地址", example = "四川省成都市武侯区天府大道123号")
    private String address;

    @Schema(description = "状态: 1=启用 0=禁用", example = "1")
    private Integer status;

    @Schema(description = "仓库分类: PHYSICAL=实体仓, VIRTUAL=虚拟仓, FORWARD=前置仓", example = "PHYSICAL")
    private String warehouseCategory;

    @Schema(description = "虚拟仓类型: PRESALE=预售仓, CAMPAIGN=大促仓, FESTIVAL=节日仓, CHANNEL=渠道仓")
    private String virtualType;

    @Schema(description = "纬度", example = "39.9042")
    private java.math.BigDecimal latitude;

    @Schema(description = "经度", example = "116.4074")
    private java.math.BigDecimal longitude;

    @Schema(description = "服务半径(km), 前置仓使用", example = "50")
    private Integer serviceRadius;

    @Schema(description = "所属总仓ID（前置仓/虚拟仓使用）")
    private Long parentWarehouseId;

    @Schema(description = "配额上限（虚拟仓使用）", example = "10000")
    private Integer quotaLimit;

    @Schema(description = "备注")
    private String remark;
}
