package com.platform.module.tms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * TMS物流公司配置表
 *
 * @author platform
 * @since 2026-01-12
 */
@Data
@TableName("tms_carrier")
public class TmsCarrier {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 物流公司编码(SF/YTO/STO/ZTO/YD/JD/BEST/EMS) */
    private String carrierCode;

    /** 物流公司名称 */
    private String carrierName;

    /** API地址 */
    private String apiUrl;

    /** AppKey */
    private String appKey;

    /** AppSecret */
    private String appSecret;

    /** 首重(kg) */
    private BigDecimal firstWeight;

    /** 首重价格(元) */
    private BigDecimal firstPrice;

    /** 续重单价(元/kg) */
    private BigDecimal additionalPrice;

    /** 是否支持到付 */
    private Boolean supportCollect;

    /** 是否支持保价 */
    private Boolean supportInsurance;

    /** 平均时效(天) */
    private Integer avgDeliveryDays;

    /** 状态(1-启用 0-禁用) */
    private Integer status;

    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
