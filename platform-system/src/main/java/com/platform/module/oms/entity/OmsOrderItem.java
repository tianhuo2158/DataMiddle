package com.platform.module.oms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * OMS订单明细表
 */
@Data
@TableName("oms_order_item")
public class OmsOrderItem {
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * OMS订单ID
     */
    private Long omsOrderId;
    
    /**
     * OMS订单号
     */
    private String omsOrderNo;
    
    // ==================== 商品信息 ====================
    
    /**
     * 平台商品ID
     */
    private String platformProductId;
    
    /**
     * 平台SKU ID
     */
    private String platformSkuId;
    
    /**
     * 数据中心商品编码
     */
    private String productCode;
    
    /**
     * 数据中心商品ID
     */
    private Long productId;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * SKU名称
     */
    private String skuName;
    
    /**
     * 规格
     */
    private String productSpec;
    
    // ==================== 数量和金额 ====================
    
    /**
     * 数量
     */
    private Integer quantity;
    
    /**
     * 单价
     */
    private BigDecimal price;
    
    /**
     * 金额
     */
    private BigDecimal amount;
    
    /**
     * 总金额（别名，与amount字段相同）
     */
    @TableField(exist = false)
    private BigDecimal totalAmount;
    
    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;
    
    // ==================== 审计字段 ====================
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    // ==================== 自定义方法 ====================
    
    /**
     * 设置总金额（同时设置amount字段）
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
        this.amount = totalAmount;
    }
    
    /**
     * 获取总金额（返回amount字段）
     */
    public BigDecimal getTotalAmount() {
        return this.amount;
    }
}
