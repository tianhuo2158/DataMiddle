package com.platform.module.production.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产环境商品基础表（对接 hy_dt.tb_spjcb）
 * 
 * @author platform
 * @since 2026-01-05
 */
@Data
@TableName("tb_spjcb")
public class ProductBase implements Serializable {

    private static final long serialVersionUID = 1L;

    // ==================== 核心信息 ====================
    
    /** 商品编码（主键） */
    @TableId("sCPBM")
    private String productCode;
    
    /** 商品代码 */
    @TableField("sCPDM")
    private String productId;
    
    /** 商品名称 */
    @TableField("sCPMC")
    private String productName;
    
    /** 商品简称 */
    @TableField("sCPJC")
    private String shortName;
    
    /** 英文名称 */
    @TableField("sYWMC")
    private String englishName;
    
    // ==================== 分类信息 ====================
    
    /** 商品属性 */
    @TableField("sCPSX")
    private String productAttribute;
    
    /** 商品类别 */
    @TableField("sCPLB")
    private String category;
    
    /** 商品分类 */
    @TableField("sCPFL")
    private String classification;
    
    /** 商品性质 */
    @TableField("sCPXZ")
    private String productNature;
    
    /** 序号 */
    @TableField("iXH")
    private Integer serialNumber;
    
    // ==================== 助记码（检索） ====================
    
    /** 编码助记码 */
    @TableField("sBMCZM")
    private String codeMnemonic;
    
    /** 拼音助记码 */
    @TableField("sPYCZM")
    private String pinyinMnemonic;
    
    /** 五笔助记码 */
    @TableField("sWBCZM")
    private String wubiMnemonic;
    
    // ==================== 计量单位 ====================
    
    /** 计量单位 */
    @TableField("sJLDW")
    private String unit;
    
    /** 入库单位 */
    @TableField("sRKDW")
    private String inboundUnit;
    
    /** 出库单位 */
    @TableField("sCKDW")
    private String outboundUnit;
    
    /** 库存单位 */
    @TableField("sKCDW")
    private String stockUnit;
    
    /** 商品单位 */
    @TableField("sSPDW")
    private String productUnit;
    
    /** 默认生产单位 */
    @TableField("sMRSCDW")
    private String defaultProductionUnit;
    
    /** 默认零售单位 */
    @TableField("sMRLSDW")
    private String defaultRetailUnit;
    
    /** 默认执行单位 */
    @TableField("sMRZXDW")
    private String defaultExecutionUnit;
    
    // ==================== 规格属性 ====================
    
    /** 品牌 */
    @TableField("sPP")
    private String brand;
    
    /** 国际条码 */
    @TableField("sGJTM")
    private String barcode;
    
    /** 规格 */
    @TableField("sGG")
    private String specification;
    
    /** 商品规格 */
    @TableField("sCPGG")
    private String productSpec;
    
    /** 商品条码 */
    @TableField("sCPTM")
    private String productBarcode;
    
    /** 固定条码 */
    @TableField("sGDTM")
    private String fixedBarcode;
    
    /** 商品销售条码 */
    @TableField("sCPXSTM")
    private String salesBarcode;
    
    // ==================== 价格信息 ====================
    
    /** 市场价格 */
    @TableField("sSSJG")
    private String marketPrice;
    
    /** 进货价 */
    @TableField("fJHSJ")
    private BigDecimal purchasePrice;
    
    /** 出库成本 */
    @TableField("fCKCB")
    private BigDecimal cost;
    
    /** 计价方式 */
    @TableField("sJJFS")
    private String pricingMethod;
    
    // ==================== 包装信息 ====================
    
    /** 称重标识 */
    @TableField("sCZBB")
    private String weightFlag;
    
    /** 执行标识 */
    @TableField("sZXBB")
    private String executionFlag;
    
    /** 包装总量 */
    @TableField("iBZZL")
    private Integer packageQuantity;
    
    /** 包装最小值 */
    @TableField("iBZZXX")
    private Integer packageMin;
    
    /** 包装最大值 */
    @TableField("iBZZSX")
    private Integer packageMax;
    
    /** 包装方式 */
    @TableField("sBZFS")
    private String packageMethod;
    
    // ==================== 质量管理 ====================
    
    /** 许可证号 */
    @TableField("sXKZH")
    private String licenseNumber;
    
    /** 存储条件 */
    @TableField("sCCTJ")
    private String storageCondition;
    
    /** 有效期 */
    @TableField("sYXQ")
    private String validPeriod;
    
    /** 质量等级 */
    @TableField("sZLDJ")
    private String qualityGrade;
    
    /** 保质期(天) */
    @TableField("iBZQ")
    private Integer shelfLifeDays;
    
    /** 保质期单位 */
    @TableField("sBZQDW")
    private String shelfLifeUnit;
    
    /** 保质期预警(天) */
    @TableField("iBZQGQYJ")
    private Integer shelfLifeWarning;
    
    /** 是否质检管理 */
    @TableField("iSFZJGL")
    private Integer qualityCheckFlag;
    
    /** 是否批次管理 */
    @TableField("iSFPCGL")
    private Integer batchManagementFlag;
    
    // ==================== 销售管理 ====================
    
    /** 建议销量 */
    @TableField("sJXSL")
    private String suggestedSales;
    
    /** 默认数量 */
    @TableField("sMRSL")
    private String defaultQuantity;
    
    /** 默认仓库 */
    @TableField("sMRCK")
    private String defaultWarehouse;
    
    // ==================== 模板信息 ====================
    
    /** 模板编号 */
    @TableField("sMBBH")
    private String templateCode;
    
    /** 模板名称 */
    @TableField("sMBMC")
    private String templateName;
    
    // ==================== 条码管理 ====================
    
    /** 条码管理 */
    @TableField("iTMGL")
    private Integer barcodeManagement;
    
    /** 销售条码启用 */
    @TableField("iXSTMQY")
    private Integer salesBarcodeEnabled;
    
    // ==================== 审计字段 ====================
    
    /** 创建人编号 */
    @TableField("sCJRBH")
    private String creatorId;
    
    /** 创建人姓名 */
    @TableField("sCJRXM")
    private String creatorName;
    
    /** 创建时间 */
    @TableField("dCJSJ")
    private LocalDateTime createTime;
    
    /** 修改人编号 */
    @TableField("sXGRBH")
    private String modifierId;
    
    /** 修改人姓名 */
    @TableField("sXGRXM")
    private String modifierName;
    
    /** 修改时间 */
    @TableField("dXGSJ")
    private LocalDateTime updateTime;
    
    /** 停用人编号 */
    @TableField("sTYRBH")
    private String disablerId;
    
    /** 停用人姓名 */
    @TableField("sTYRXM")
    private String disablerName;
    
    /** 停用时间 */
    @TableField("dTYSJ")
    private LocalDateTime disableTime;
    
    /** 使用标志 (0-停用 1-启用) */
    @TableField("iSYBZ")
    private Integer enableFlag;
    
    // ==================== 附件字段 ====================
    
    /** 附件1 */
    @TableField("sFJ1")
    private String attachment1;
    
    /** 附件2 */
    @TableField("sFJ2")
    private String attachment2;
    
    /** 附件3 */
    @TableField("sFJ3")
    private String attachment3;
}
