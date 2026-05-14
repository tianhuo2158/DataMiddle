package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员行为日志表
 * 记录小程序端用户行为：浏览、搜索、加购、下单、分享、收藏等
 * 用于支撑 RFM 计算、个性化推荐、分群打标
 */
@Data
@TableName("member_behavior_log")
public class MemberBehaviorLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 会员ID（未登录时为null）
     */
    private Long memberId;

    /**
     * 行为类型
     * VIEW_PRODUCT    - 浏览商品
     * VIEW_CATEGORY   - 浏览分类
     * SEARCH          - 搜索
     * ADD_CART        - 加入购物车
     * REMOVE_CART     - 移出购物车
     * CREATE_ORDER    - 创建订单
     * PAY_ORDER       - 支付订单
     * CANCEL_ORDER    - 取消订单
     * SHARE_PRODUCT   - 分享商品
     * COLLECT         - 收藏商品
     * REVIEW          - 发表评价
     * SIGN_IN         - 签到
     * COUPON_RECEIVE  - 领取优惠券
     * COUPON_USE      - 使用优惠券
     */
    private String behaviorType;

    /**
     * 关联对象类型：PRODUCT / CATEGORY / ORDER / KEYWORD / COUPON
     */
    private String targetType;

    /**
     * 关联对象ID（商品ID/分类ID/订单ID等）
     */
    private Long targetId;

    /**
     * 关联对象名称/关键词（冗余存储，便于分析）
     */
    private String targetName;

    /**
     * 行为发生时的页面路径（如 /pages/product/detail）
     */
    private String pagePath;

    /**
     * 来源页面（上一页路径）
     */
    private String refPage;

    /**
     * 停留时长（秒，仅 VIEW 类型有效）
     */
    private Integer staySeconds;

    /**
     * 行为金额（仅 CREATE_ORDER/PAY_ORDER 时有值）
     */
    private BigDecimal amount;

    /**
     * 商品品类（冗余，便于品类偏好分析）
     */
    private String productCategory;

    /**
     * 设备标识（匿名用户设备指纹）
     */
    private String deviceId;

    /**
     * 渠道来源：MINIAPP / H5 / POS / WEB
     */
    private String channel;

    /**
     * 门店ID（多门店场景）
     */
    private Long storeId;

    /**
     * 扩展属性（JSON格式，存放额外信息）
     */
    private String extData;

    /**
     * 行为发生时间（精确到秒，客户端上报时间）
     */
    private LocalDateTime behaviorTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 逻辑删除（一般不删，仅用于异常数据清理）
     */
    @TableLogic
    private Integer isDeleted;
}
