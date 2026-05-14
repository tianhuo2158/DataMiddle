package com.platform.module.crm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * CRM同步日志实体类
 */
@Data
@TableName("crm_sync_log")
public class CrmSyncLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 同步类型: ORDER_TO_PROFILE/MANUAL_REFRESH */
    private String syncType;

    /** 客户ID */
    private Long customerId;

    /** 关联订单号 */
    private String orderNo;

    /** 同步前快照(JSON) */
    private String beforeData;

    /** 同步后快照(JSON) */
    private String afterData;

    /** 同步状态: 1-成功 2-失败 */
    private Integer status;

    /** 失败原因 */
    private String errorMsg;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
