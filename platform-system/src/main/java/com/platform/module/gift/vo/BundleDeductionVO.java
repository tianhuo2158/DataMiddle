package com.platform.module.gift.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 礼盒BOM拆解结果VO
 * 一个礼盒销售后需要从总仓/各虚拟仓扣减的明细
 */
@Data
public class BundleDeductionVO {

    /** 礼盒商品ID */
    private Long bundleProductId;
    private String bundleProductCode;
    private String bundleProductName;

    /** 销售数量（礼盒个数） */
    private Integer saleQty;

    /** 出库渠道 */
    private String channelTag;

    /** 礼盒BOM拆解明细 */
    private List<BomItemDeductVO> items;

    /** 赠品配额是否充足 */
    private Boolean giftQuotaSufficient;

    /** 不足时的缺口说明 */
    private String shortageDetail;

    /** 总成本 */
    private BigDecimal totalGiftCost;

    @Data
    public static class BomItemDeductVO {
        /** 原料/组件商品ID */
        private Long materialId;
        private String materialCode;
        private String materialName;

        /** 是否赠品组件 */
        private Boolean isGiftItem;

        /** 单件礼盒用量 */
        private BigDecimal quantityPerBundle;

        /** 本次需扣减总量 = quantityPerBundle × saleQty */
        private Integer needDeductQty;

        /** 配额来源仓库 */
        private Long allocId;
        private Long warehouseId;
        private String warehouseName;

        /** 当前可用配额/库存 */
        private Integer availableQty;

        /** 是否充足 */
        private Boolean sufficient;

        /** 成本归属 */
        private String costCenter;

        /** 单位成本 */
        private BigDecimal costPerUnit;
    }
}
