package com.platform.module.analytics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * ETL 同步日志实体（对应 MySQL tb_etl_sync_log）
 */
@Data
@TableName("tb_etl_sync_log")
public class EtlSyncLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 目标ODS表名 */
    private String tableName;

    /** 同步类型: FULL / INCREMENTAL */
    private String syncType;

    /** 状态: PENDING / RUNNING / SUCCESS / FAILED / SKIPPED */
    private String status;

    /** MySQL导出行数 */
    private Integer sourceRows;

    /** 成功写入Doris行数 */
    private Integer syncedRows;

    /** 失败行数 */
    private Integer failedRows;

    /** 本次同步完成时间 */
    private LocalDateTime lastSyncTime;

    /** 最大已同步ID（增量游标） */
    private Long lastMaxId;

    /** 错误信息 */
    private String errorMsg;

    /** 耗时（毫秒） */
    private Integer durationMs;

    /** 触发方式: SCHEDULER / MANUAL */
    private String triggerType;

    /** 手动触发者 */
    private String triggeredBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
