package com.platform.module.mall.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品评价VO（用于前端展示）
 */
@Data
public class ReviewVO {

    private Long id;

    /** 用户昵称（匿名时显示 "匿名用户"） */
    private String nickname;

    /** 用户头像 */
    private String avatar;

    /** 星级 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 评价图片列表 */
    private List<String> imageList;

    /** 是否匿名 */
    private Integer isAnonymous;

    /** 点赞数 */
    private Integer likeCount;

    /** 商家回复 */
    private String replyContent;

    /** 商家回复时间 */
    private LocalDateTime replyTime;

    /** 评价时间 */
    private LocalDateTime createTime;
}
