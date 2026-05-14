package com.platform.module.analytics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * ETL 任务步骤明细日志（对应 MySQL tb_etl_task_detail）
 */
@Data
@TableName("tb_etl_task_detail")
public class EtlTaskDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联 tb_etl_sync_log.id */
    private Long syncLogId;

    /** 表名 */
    private String tableName;

    /** 步骤名 */
    private String step;

    /** 日志内容 */
    private String message;

    /** 级别: INFO / WARN / ERROR */
    private String level;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
