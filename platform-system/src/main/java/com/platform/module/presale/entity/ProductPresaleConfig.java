package com.platform.module.presale.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预售商品配置
 * 定义某个商品在某次预售活动中的定金/尾款/预售价/发货日等规则
 */
@Data
@TableName("product_presale_config")
public class ProductPresaleConfig {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联预售活动ID */
    private Long activityId;

    /** 商品ID（关联tb_product） */
    private Long productId;

    /** 商品名称（冗余，快速展示） */
    private String productName;

    /** 商品编码（冗余） */
    private String productCode;

    /** 预售价（客户实际支付总价） */
    private BigDecimal presalePrice;

    /** 定金金额（固定金额模式，与depositRatio二选一） */
    private BigDecimal depositAmount;

    /** 定金比例（0.1~1.0，如0.30表示30%） */
    private BigDecimal depositRatio;

    /** 尾款金额（=presalePrice - depositAmount，自动计算冗余存储） */
    private BigDecimal balanceAmount;

    /** 预计发货日 */
    private LocalDate estimatedShipDate;

    /** 最晚发货日（超出则触发自动退款） */
    private LocalDate latestShipDate;

    /** 本配置的预售数量上限（单商品维度，活动整体配额在VirtualWarehouseQuota） */
    private Integer presaleQtyLimit;

    /** 已售数量（实时更新） */
    private Integer soldQty;

    /** 每人限购数量（0=不限） */
    private Integer limitPerUser;

    /** 是否使用活动虚拟仓配额：1-是 0-否（0时用presaleQtyLimit） */
    private Integer useVirtualQuota;

    /** 商品图片URL（冗余，展示用） */
    private String productImage;

    /** 规格描述（冗余） */
    private String specification;

    /** 备注/活动说明 */
    private String remark;

    /** 状态：ACTIVE-有效 INACTIVE-停用 */
    private String status;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
}
