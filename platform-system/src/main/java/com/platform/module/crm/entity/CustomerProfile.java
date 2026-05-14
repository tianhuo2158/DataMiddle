package com.platform.module.crm.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 客户画像实体类
 */
@Data
@TableName("customer_profile")
public class CustomerProfile implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联客户ID */
    private Long customerId;

    /** 客户编码 */
    private String customerCode;

    /** 最近下单时间 (R - Recency) */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime lastOrderTime;

    /** 累计订单数 (F - Frequency) */
    private Integer orderCount;

    /** 累计消费金额 (M - Monetary) */
    private BigDecimal totalAmount;

    /** 平均订单金额 */
    private BigDecimal avgOrderAmount;

    /** 偏好品类 */
    private String topCategory;

    /** 偏好SKU编码 */
    private String topProductCode;

    /** 偏好SKU名称 */
    private String topProductName;

    /** RFM综合评分 (0-100) */
    private BigDecimal rfmScore;

    /** 客户等级: S/A/B/C/D */
    private String customerLevel;

    /** 平均购买周期(天) */
    private Integer avgPurchaseCycle;

    /** 预测下次下单时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime predictedNextOrder;

    /** 偏好季节 */
    private String preferSeason;

    /** 标签(逗号分隔) */
    private String tags;

    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
