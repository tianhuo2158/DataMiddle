package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品主数据实体类（与数据库tb_product表完全对应）
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@TableName("tb_product")
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** 商品类型 */
    private String productType;

    /** 规格 */
    private String productSpec;

    /** 商品图片URL */
    private String productImage;

    /** 单位 */
    private String unit;

    /** 分类（文本，兼容旧数据） */
    private String category;

    /** 分类ID（关联tb_product_category） */
    private Long categoryId;

    /** 品牌ID（关联tb_product_brand） */
    private Long brandId;

    /** 商品描述 */
    private String description;

    /** 商品详情（富文本/HTML） */
    private String detail;

    /** 关键词（搜索用，逗号分隔） */
    private String keywords;

    /** 商品重量（克） */
    private BigDecimal weight;

    /** 采购价 */
    private BigDecimal purchasePrice;

    /** 销售价 */
    private BigDecimal salePrice;

    /** 市场价（划线价） */
    private BigDecimal marketPrice;

    /** 是否赠品: 0-普通商品 1-赠品 */
    private Integer isGift;

    /** 赠品类型: FREEBIE/SAMPLE/BUNDLE_PART/ADDON */
    private String giftType;

    /** 赠品成本归属中心: MARKETING/SALES/CHANNEL */
    private String giftCostCenter;

    /** 是否礼盒/组合商品: 0-否 1-是 */
    private Integer isBundle;

    /** 是否有SKU规格：0-无 1-有 */
    private Integer hasSku;

    /** 状态: 0-停用 1-启用 */
    private Integer status;

    /** 逻辑删除 */
    @TableLogic
    private Integer isDeleted;

    /** 法人主体ID */
    private Long legalEntityId;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 创建人 */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 更新人 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
}
