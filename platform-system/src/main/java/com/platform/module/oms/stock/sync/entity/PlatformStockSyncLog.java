package com.platform.module.oms.stock.sync.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 平台库存同步记录
 */
@Data
@TableName("oms_platform_stock_sync_log")
public class PlatformStockSyncLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String batchNo;

    private String platformCode;

    private String syncType;

    private Long productId;

    private String productSku;

    private String productName;

    private Integer stockBefore;

    private Integer stockAfter;

    private String syncStatus;

    private String errorMessage;

    private Integer retryCount;

    private String requestData;

    private String responseData;

    private LocalDateTime syncTime;

    private Integer durationMs;

    private LocalDateTime createdTime;
}
