package com.platform.module.oms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 电商平台配置表
 */
@Data
@TableName("oms_platform_config")
public class OmsPlatformConfig {
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 平台类型(TAOBAO/JD/PDD/MEITUAN)
     */
    private String platformType;
    
    /**
     * 平台名称
     */
    private String platformName;
    
    // ==================== API配置 ====================
    
    /**
     * AppKey
     */
    private String appKey;
    
    /**
     * AppSecret
     */
    private String appSecret;
    
    /**
     * API地址
     */
    private String apiUrl;
    
    // ==================== 拉单配置 ====================
    
    /**
     * 拉单间隔(秒)
     */
    private Integer pullInterval;
    
    /**
     * 是否启用拉单
     */
    private Boolean pullEnabled;
    
    /**
     * 最后拉单时间
     */
    private LocalDateTime lastPullTime;
    
    // ==================== 状态 ====================
    
    /**
     * 状态(1-启用 0-禁用)
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
    
    // ==================== 审计字段 ====================
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
