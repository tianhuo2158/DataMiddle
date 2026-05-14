package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分兑换记录实体类
 *
 * @author Platform
 * @date 2026-02-07
 */
@Data
@TableName("mall_points_exchange")
public class MallPointsExchange implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 兑换单号
     */
    private String exchangeNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 微信OpenID
     */
    private String openid;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品编号
     */
    private String productCode;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 消耗积分
     */
    private Integer pointsConsumed;
    
    /**
     * 商品成本
     */
    private BigDecimal productCost;
    
    /**
     * 兑换状态（1-待发货 2-已发货 3-已完成 4-已取消）
     */
    private Integer status;
    
    /**
     * 兑换时间
     */
    private LocalDateTime exchangeTime;
    
    /**
     * 发货时间
     */
    private LocalDateTime deliveryTime;
    
    /**
     * 完成时间
     */
    private LocalDateTime completeTime;
    
    /**
     * 取消时间
     */
    private LocalDateTime cancelTime;
    
    /**
     * 取消原因
     */
    private String cancelReason;
    
    /**
     * 收货人
     */
    private String receiverName;
    
    /**
     * 联系电话
     */
    private String receiverPhone;
    
    /**
     * 收货地址
     */
    private String receiverAddress;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
