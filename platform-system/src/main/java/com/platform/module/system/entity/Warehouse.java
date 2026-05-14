package com.platform.module.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 仓库信息实体类
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@TableName("tb_warehouse")
public class Warehouse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 集团编码 */
    @TableField("sJTBM")
    private String groupCode;

    /** 仓库编码 */
    @TableField("sCKBM")
    private String warehouseCode;

    /** 仓库名称 */
    @TableField("sCKMC")
    private String warehouseName;

    /** 仓库类型: 1=成品库,2=原料库,3=中转库 */
    @TableField("iCKLX")
    private Integer warehouseType;

    /** 所属法人主体ID */
    @TableField("iFRZTID")
    private Long legalEntityId;

    /** 法人主体名称 */
    @TableField("sFRZTMC")
    private String legalEntityName;

    /** 仓库负责人 */
    @TableField("sFZR")
    private String manager;

    /** 联系电话 */
    @TableField("sLXDH")
    private String contactPhone;

    /** 仓库地址 */
    @TableField("sDZ")
    private String address;

    /** 省份 */
    @TableField("sProvince")
    private String province;

    /** 城市 */
    @TableField("sCity")
    private String city;

    /** 区县 */
    @TableField("sDistrict")
    private String district;

    /** 优先级: 1-10,数字越小优先级越高 */
    @TableField("iYXJ")
    private Integer priority;

    /** 状态: 1=启用,0=禁用 */
    @TableField("iXTSY")
    private Integer status;

    /** 仓库分类: PHYSICAL=实体仓, VIRTUAL=虚拟仓, FORWARD=前置仓 */
    @TableField("warehouse_category")
    private String warehouseCategory;

    /** 虚拟仓类型: PRESALE=预售仓, CAMPAIGN=大促仓, FESTIVAL=节日仓, CHANNEL=渠道仓 (仅虚拟仓填写) */
    @TableField("virtual_type")
    private String virtualType;

    /** 纬度 */
    @TableField("latitude")
    private java.math.BigDecimal latitude;

    /** 经度 */
    @TableField("longitude")
    private java.math.BigDecimal longitude;

    /** 服务半径(km), 前置仓使用 */
    @TableField("service_radius")
    private Integer serviceRadius;

    /** 所属总仓ID（前置仓/虚拟仓使用） */
    @TableField("parent_warehouse_id")
    private Long parentWarehouseId;

    /** 配额上限（虚拟仓使用） */
    @TableField("quota_limit")
    private Integer quotaLimit;

    /** 备注 */
    @TableField("sBZ")
    private String remark;

    /** 创建时间 */
    @TableField("dCJSJ")
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField("dXGSJ")
    private LocalDateTime updateTime;
}
