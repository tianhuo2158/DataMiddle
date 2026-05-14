package com.platform.module.integration.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据同步日志表
 */
@Data
@TableName("sync_log")
@Schema(description = "数据同步日志")
public class SyncLog {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "日志级别(1-DEBUG 2-INFO 3-WARN 4-ERROR)")
    private Integer logLevel;

    @Schema(description = "日志内容")
    private String logContent;

    @Schema(description = "异常堆栈")
    private String stackTrace;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
