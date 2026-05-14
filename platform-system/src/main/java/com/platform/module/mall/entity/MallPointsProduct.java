package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分兑换商品配置实体类
 *
 * @author Platform
 * @date 2026-02-07
 */
@Data
@TableName("mall_points_product")
public class MallPointsProduct implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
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
     * 商品成本
     */
    private BigDecimal productCost;
    
    /**
     * 库存数量
     */
    private Integer stockQuantity;
    
    /**
     * 每日限兑次数（0=不限）
     */
    private Integer dailyLimit;
    
    /**
     * 排序号
     */
    private Integer sortOrder;
    
    /**
     * 商品状态（1-上架 0-下架）
     */
    private Integer status;
    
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
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
