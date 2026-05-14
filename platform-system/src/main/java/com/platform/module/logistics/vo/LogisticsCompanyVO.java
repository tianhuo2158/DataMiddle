package com.platform.module.logistics.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流公司VO
 *
 * @author system
 * @since 2026-01-26
 */
@Data
public class LogisticsCompanyVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 物流公司编码
     */
    private String companyCode;

    /**
     * 物流公司名称
     */
    private String companyName;

    /**
     * API类型
     */
    private String apiType;

    /**
     * 物流跟踪URL模板
     */
    private String trackingUrlTemplate;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
}
