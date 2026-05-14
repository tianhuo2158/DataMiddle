package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * BOM物料清单明细表实体类
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@TableName("tb_bom_detail")
public class BomDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** BOM主表ID */
    private Long bomId;

    /** BOM编码 */
    private String bomCode;

    /** 原料商品ID */
    private Long materialId;

    /** 原料商品编码 */
    private String materialCode;

    /** 原料商品名称 */
    private String materialName;

    /** 原料类型: 1-原料 2-半成品 4-耗材 */
    private Integer materialType;

    /** 用量 */
    private BigDecimal quantity;

    /** 单位 */
    private String unit;

    /** 损耗率(%) */
    private BigDecimal lossRate;
    
    /** 序号 */
    private Integer sequence;
    
    /** 状态: 0-停用 1-启用 */
    private Integer status;

    /** 是否赠品组件: 0-主商品 1-赠品 */
    private Integer isGiftItem;

    /** 赠品成本归属: MARKETING/SALES/CHANNEL */
    private String costCenter;

    /** 配额渠道标签: PRESALE/CAMPAIGN/PRIVATE_DOMAIN/OFFLINE */
    private String quotaChannel;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer isDeleted;
}
