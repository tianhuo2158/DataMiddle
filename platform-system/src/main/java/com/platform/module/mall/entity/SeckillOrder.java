package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 秒杀用户购买记录（DB层限购依据）
 * 每成功购买一次就插入一条，查询 SUM(quantity) 判断是否超过 limitPerUser
 */
@Data
@TableName("mall_seckill_order")
public class SeckillOrder {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long activityId;
    private Long productId;
    private Long userId;
    private Integer quantity;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
