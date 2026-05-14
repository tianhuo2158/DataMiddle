package com.platform.module.mall.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分兑换商品VO
 *
 * @author Platform
 * @date 2026-02-07
 */
@Data
public class PointsProductVO {
    
    /**
     * 商品ID
     */
    private Long id;
    
    /**
     * 商品编号
     */
    private String productCode;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品图片
     */
    private String productImage;
    
    /**
     * 所需积分
     */
    private Integer requiredPoints;
    
    /**
     * 库存数量
     */
    private Integer stockQuantity;
    
    /**
     * 每日限兑次数
     */
    private Integer dailyLimit;
    
    /**
     * 商品描述
     */
    private String description;
    
    /**
     * 活动开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 活动结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 用户当前积分
     */
    private Integer userAvailablePoints;
    
    /**
     * 今日已兑换次数
     */
    private Integer todayExchangeCount;
    
    /**
     * 是否可兑换
     */
    private Boolean canExchange;
    
    /**
     * 不可兑换原因
     */
    private String cannotExchangeReason;
}
