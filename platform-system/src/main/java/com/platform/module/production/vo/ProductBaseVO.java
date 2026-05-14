package com.platform.module.production.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产环境商品信息VO
 * 
 * @author platform
 * @since 2026-01-05
 */
@Data
@Schema(description = "生产环境商品信息")
public class ProductBaseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品编码")
    private String productCode;
    
    @Schema(description = "商品代码")
    private String productId;
    
    @Schema(description = "商品名称")
    private String productName;
    
    @Schema(description = "商品简称")
    private String shortName;
    
    @Schema(description = "英文名称")
    private String englishName;
    
    @Schema(description = "商品类别")
    private String category;
    
    @Schema(description = "商品分类")
    private String classification;
    
    @Schema(description = "品牌")
    private String brand;
    
    @Schema(description = "规格")
    private String specification;
    
    @Schema(description = "商品规格")
    private String productSpec;
    
    @Schema(description = "计量单位")
    private String unit;
    
    @Schema(description = "入库单位")
    private String inboundUnit;
    
    @Schema(description = "出库单位")
    private String outboundUnit;
    
    @Schema(description = "库存单位")
    private String stockUnit;
    
    @Schema(description = "国际条码")
    private String barcode;
    
    @Schema(description = "商品条码")
    private String productBarcode;
    
    @Schema(description = "市场价格")
    private String marketPrice;
    
    @Schema(description = "进货价")
    private BigDecimal purchasePrice;
    
    @Schema(description = "出库成本")
    private BigDecimal cost;
    
    @Schema(description = "保质期(天)")
    private Integer shelfLifeDays;
    
    @Schema(description = "保质期单位")
    private String shelfLifeUnit;
    
    @Schema(description = "是否批次管理 0-否 1-是")
    private Integer batchManagementFlag;
    
    @Schema(description = "是否质检管理 0-否 1-是")
    private Integer qualityCheckFlag;
    
    @Schema(description = "默认仓库")
    private String defaultWarehouse;
    
    @Schema(description = "模板编号")
    private String templateCode;
    
    @Schema(description = "模板名称")
    private String templateName;
    
    @Schema(description = "拼音助记码")
    private String pinyinMnemonic;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    @Schema(description = "修改时间")
    private LocalDateTime updateTime;
    
    @Schema(description = "使用标志 0-停用 1-启用")
    private Integer enableFlag;
}
