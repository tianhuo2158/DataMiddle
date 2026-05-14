package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品视频表
 */
@Data
@TableName("mall_product_video")
public class ProductVideo {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 视频标题 */
    private String title;

    /**
     * 分类：lamb/beef/rice/bbq/fresh/gift
     */
    private String category;

    /** 封面图 URL */
    private String cover;

    /** 视频播放地址 */
    private String url;

    /** 关联商品ID（可选） */
    private Long productId;

    /** 关联商品名称（冗余） */
    private String productName;

    /** 商品展示价格（冗余，供视频卡片展示） */
    private BigDecimal price;

    /** 播放次数 */
    private Integer playCount;

    /** 状态：1启用 0禁用 */
    private Integer status;

    /** 排序（越小越靠前） */
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
