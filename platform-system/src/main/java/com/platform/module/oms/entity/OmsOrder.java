package com.platform.module.oms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * OMS订单主表
 */
@Data
@TableName("oms_order")
public class OmsOrder {
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * OMS订单号
     */
    private String omsOrderNo;
    
    /**
     * 平台订单号
     */
    private String platformOrderNo;
    
    /**
     * 平台类型(TAOBAO/JD/PDD/MEITUAN)
     */
    private String platformType;
    
    // ==================== 客户信息 ====================
    
    /**
     * 买家昵称
     */
    private String buyerNick;
    
    /**
     * 买家ID
     */
    private String buyerId;
    
    /**
     * 收货人
     */
    private String receiverName;
    
    /**
     * 联系电话
     */
    private String receiverPhone;
    
    /**
     * 省
     */
    private String receiverProvince;
    
    /**
     * 市
     */
    private String receiverCity;
    
    /**
     * 区
     */
    private String receiverDistrict;
    
    /**
     * 详细地址
     */
    private String receiverAddress;

    /**
     * 收货地址纬度（用于Haversine精确路由）
     */
    @TableField("receiver_lat")
    private java.math.BigDecimal receiverLat;

    /**
     * 收货地址经度（用于Haversine精确路由）
     */
    @TableField("receiver_lng")
    private java.math.BigDecimal receiverLng;

    // ==================== 金额信息 ====================
    
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 实付金额
     */
    private BigDecimal payAmount;
    
    /**
     * 运费
     */
    private BigDecimal freight;
    
    /**
     * 运费金额（别名，与freight字段相同）
     */
    @TableField(exist = false)
    private BigDecimal freightAmount;
    
    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;
    
    // ==================== 状态信息 ====================
    
    /**
     * 订单状态
     * 1-待处理 2-已路由 3-已推送 4-已完成 5-异常
     */
    private Integer orderStatus;
    
    /**
     * 支付状态
     * 1-未支付 2-已支付
     */
    private Integer payStatus;
    
    /**
     * 支付时间
     */
    private LocalDateTime payTime;
    
    /**
     * 平台下单时间
     */
    private LocalDateTime platformCreateTime;
    
    /**
     * 买家留言
     */
    private String buyerMessage;
    
    /**
     * 备注
     */
    private String remark;
    
    // ==================== 路由信息 ====================
    
    /**
     * 路由仓库ID
     */
    private Long routedWarehouseId;
    
    /**
     * 路由法人主体ID
     */
    private Long routedLegalEntityId;
    
    /**
     * 路由原因
     */
    private String routingReason;
    
    /**
     * 路由时间
     */
    private LocalDateTime routingTime;
    
    // ==================== 推送信息 ====================
    
    /**
     * 是否已推送数据中心
     */
    private Boolean pushedToPlatform;
    
    /**
     * 数据中心订单ID
     */
    private Long platformOrderId;
    
    /**
     * 推送时间
     */
    private LocalDateTime pushTime;
    
    /**
     * 推送失败原因
     */
    private String pushError;
    
    /**
     * 父订单ID（拆单时使用）
     */
    private Long parentOrderId;
    
    // ==================== 审计字段 ====================
    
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
    
    /**
     * 创建人
     */
    private String createBy;
    
    /**
     * 更新人
     */
    private String updateBy;
    
    // ==================== 关联数据 ====================
    
    /**
     * 订单明细列表（不存储到数据库）
     */
    @TableField(exist = false)
    private List<OmsOrderItem> items;
    
    // ==================== 自定义方法 ====================
    
    /**
     * 设置运费金额（同时设置freight字段）
     */
    public void setFreightAmount(BigDecimal freightAmount) {
        this.freightAmount = freightAmount;
        this.freight = freightAmount;
    }
    
    /**
     * 获取运费金额（返回freight字段）
     */
    public BigDecimal getFreightAmount() {
        return this.freight;
    }
}
