package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 商品评价实体类
 */
@Data
@TableName("mall_product_review")
public class MallProductReview {

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 商品ID */
    private Long productId;

    /** 用户ID */
    private Long userId;

    /** 订单ID */
    private Long orderId;

    /** 订单项ID */
    private Long orderItemId;

    /** 星级评分(1-5) */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 评价图片（多张逗号分隔） */
    private String images;

    /** 是否匿名(0-否 1-是) */
    private Integer isAnonymous;

    /** 状态(0-待审核 1-已显示 2-已隐藏) */
    private Integer status;

    /** 商家回复 */
    private String replyContent;

    /** 商家回复时间 */
    private LocalDateTime replyTime;

    /** 点赞数 */
    private Integer likeCount;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
