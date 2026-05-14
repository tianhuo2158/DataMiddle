package com.platform.module.integration.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据同步任务表
 */
@Data
@TableName("sync_task")
@Schema(description = "数据同步任务")
public class SyncTask {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "任务类型(1-主数据同步 2-业务单据同步 3-库存同步 4-对账)")
    private Integer taskType;

    @Schema(description = "同步方向(1-中台→外部 2-外部→中台)")
    private Integer syncDirection;

    @Schema(description = "目标系统(wdt-旺店通 wms-WMS yml-云牧联)")
    private String targetSystem;

    @Schema(description = "数据类型(product-商品 customer-客户 supplier-供应商 etc)")
    private String dataType;

    @Schema(description = "业务主键(如商品ID、订单ID)")
    private Long businessId;

    @Schema(description = "业务编码(如商品编码、订单编号)")
    private String businessCode;

    @Schema(description = "同步状态(1-待同步 2-同步中 3-同步成功 4-同步失败)")
    private Integer status;

    @Schema(description = "请求数据")
    private String requestData;

    @Schema(description = "响应数据")
    private String responseData;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "重试次数")
    private Integer retryCount;

    @Schema(description = "最大重试次数")
    private Integer maxRetryCount;

    @Schema(description = "下次重试时间")
    private LocalDateTime nextRetryTime;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "完成时间")
    private LocalDateTime completeTime;

    @Schema(description = "耗时(毫秒)")
    private Long duration;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建人")
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新人")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "是否删除(0-未删除 1-已删除)")
    @TableLogic
    private Integer deleted;
}
