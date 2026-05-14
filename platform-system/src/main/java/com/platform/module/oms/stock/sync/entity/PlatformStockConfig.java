package com.platform.module.oms.stock.sync.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 平台库存同步配置
 */
@Data
@TableName("oms_platform_stock_config")
public class PlatformStockConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String platformCode;

    private String platformName;

    private Boolean enabled;

    private String syncMode;

    private Integer syncInterval;

    private Integer batchSize;

    private Integer retryTimes;

    private Integer retryInterval;

    private String apiUrl;

    private String apiKey;

    private String apiSecret;

    private String configJson;

    private String createdBy;

    private LocalDateTime createdTime;

    private String updatedBy;

    private LocalDateTime updatedTime;
}
