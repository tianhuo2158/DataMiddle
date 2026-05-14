package com.platform.module.integration.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 同步记录表(记录最后一次同步时间,用于增量同步)
 */
@Data
@TableName("sync_record")
@Schema(description = "同步记录")
public class SyncRecord {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "目标系统(wdt-旺店通 wms-WMS yml-云牧联)")
    private String targetSystem;

    @Schema(description = "数据类型(product-商品 customer-客户 supplier-供应商 etc)")
    private String dataType;

    @Schema(description = "最后同步时间")
    private LocalDateTime lastSyncTime;

    @Schema(description = "最后同步成功时间")
    private LocalDateTime lastSuccessTime;

    @Schema(description = "同步数量")
    private Integer syncCount;

    @Schema(description = "成功数量")
    private Integer successCount;

    @Schema(description = "失败数量")
    private Integer failCount;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
