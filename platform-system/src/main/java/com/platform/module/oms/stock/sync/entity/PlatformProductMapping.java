package com.platform.module.oms.stock.sync.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 平台商品映射
 */
@Data
@TableName("oms_platform_product_mapping")
public class PlatformProductMapping {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String platformCode;

    private Long localProductId;

    private String localSku;

    private String platformProductId;

    private String platformSku;

    private String platformProductName;

    private String mappingStatus;

    private LocalDateTime lastSyncTime;

    private Integer lastSyncStock;

    private String createdBy;

    private LocalDateTime createdTime;

    private String updatedBy;

    private LocalDateTime updatedTime;
}
