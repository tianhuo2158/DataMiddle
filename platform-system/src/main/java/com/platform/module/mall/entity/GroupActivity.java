package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拼团活动表
 */
@Data
@TableName("mall_group_activity")
public class GroupActivity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联活动ID */
    private Long activityId;

    /** 活动名称 */
    private String activityName;

    /** 成团所需人数 */
    private Integer groupSize;

    /** 拼团有效时长（小时） */
    private Integer validHours;

    /** 是否允许老团员参团：0-不允许 1-允许 */
    private Integer allowOldUser;

    /** 是否模拟成团（凑不满时系统自动补充）：0-否 1-是 */
    private Integer virtualGroup;

    /** 最低拼团价 */
    private BigDecimal minGroupPrice;

    /** 活动开始时间 */
    private LocalDateTime startTime;

    /** 活动结束时间 */
    private LocalDateTime endTime;

    /** 状态：ACTIVE-进行中 ENDED-已结束 */
    private String status;

    /** 已开团数量 */
    private Integer groupCount;

    /** 已成团数量 */
    private Integer successCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
