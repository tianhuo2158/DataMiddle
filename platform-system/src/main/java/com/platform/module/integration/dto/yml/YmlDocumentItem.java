package com.platform.module.integration.dto.yml;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 云牧联单据明细行（通用）
 */
@Data
public class YmlDocumentItem {

    /** 商品编码 */
    private String cpbm;

    /** 商品名称 */
    private String cpmc;

    /** 规格 */
    private String gg;

    /** 计量单位 */
    private String dw;

    /** 数量 */
    private BigDecimal sl;

    /** 单价 */
    private BigDecimal dj;

    /** 金额 */
    private BigDecimal je;

    /** 批次号 */
    private String pch;

    /** 仓库编号 */
    private String ckbh;

    /** 仓库名称 */
    private String ckmc;

    /** 货位编号 */
    private String hwbh;

    /** 备注 */
    private String bz;
}
