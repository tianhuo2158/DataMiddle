package com.platform.module.crm.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

/**
 * 订单完成事件（触发CRM画像更新）
 */
@Getter
public class OrderCompletedEvent extends ApplicationEvent {

    /** 客户ID */
    private final Long customerId;

    /** 订单号 */
    private final String orderNo;

    /** 订单金额 */
    private final BigDecimal orderAmount;

    /** 品类编码 */
    private final String categoryCode;

    public OrderCompletedEvent(Object source, Long customerId, String orderNo,
                                BigDecimal orderAmount, String categoryCode) {
        super(source);
        this.customerId = customerId;
        this.orderNo = orderNo;
        this.orderAmount = orderAmount;
        this.categoryCode = categoryCode;
    }
}
