package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 秒杀活动表
 */
@Data
@TableName("mall_seckill_activity")
public class SeckillActivity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联活动ID */
    private Long activityId;

    /** 活动名称（冗余快速查询） */
    private String activityName;

    /** 秒杀场次（如：10点场、14点场） */
    private String sessionName;

    /** 场次开始时间（每日循环用时分） */
    private String sessionStartTime;

    /** 场次结束时间 */
    private String sessionEndTime;

    /** 场次日期（具体日期场次） */
    private LocalDateTime sessionDate;

    /** 秒杀开始时间（精确时间点） */
    private LocalDateTime seckillStartTime;

    /** 秒杀结束时间 */
    private LocalDateTime seckillEndTime;

    /** 状态：UPCOMING-即将开始 ACTIVE-进行中 ENDED-已结束 */
    private String status;

    /** 背景图 */
    private String bannerImage;

    /** 最低价格（用于展示） */
    private BigDecimal minPrice;

    /** 参与商品数量 */
    private Integer productCount;

    /** 排序 */
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
