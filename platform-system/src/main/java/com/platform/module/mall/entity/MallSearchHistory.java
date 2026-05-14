package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 商品搜索历史
 */
@Data
@TableName("mall_search_history")
public class MallSearchHistory {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（游客为null）
     */
    private Long userId;

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 搜索次数（热搜统计用）
     */
    private Integer searchCount;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
