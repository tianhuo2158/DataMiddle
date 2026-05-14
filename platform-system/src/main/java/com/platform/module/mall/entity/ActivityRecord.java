package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 活动参与记录（用于限购校验）
 */
@Data
@TableName("mall_activity_record")
public class ActivityRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 用户ID */
    private Long userId;

    /** 关联订单号 */
    private String orderNo;

    /** 参与数量 */
    private Integer quantity;

    /** 参与状态：SUCCESS-成功 FAILED-失败 CANCELLED-已取消 */
    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
