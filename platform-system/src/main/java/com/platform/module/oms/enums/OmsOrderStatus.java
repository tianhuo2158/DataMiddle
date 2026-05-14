package com.platform.module.oms.enums;

import lombok.Getter;

/**
 * OMS订单状态枚举
 */
@Getter
public enum OmsOrderStatus {
    
    /**
     * 1-待路由
     */
    PENDING_ROUTING(1, "待路由", "订单已拉取，等待路由到仓库"),
    
    /**
     * 2-已路由
     */
    ROUTED(2, "已路由", "订单已路由到仓库，等待推送到数据中心"),
    
    /**
     * 3-已推送
     */
    PUSHED(3, "已推送", "订单已推送到数据中心，等待WMS处理"),
    
    /**
     * 4-已完成
     */
    COMPLETED(4, "已完成", "订单已完成发货"),
    
    /**
     * 5-异常
     */
    EXCEPTION(5, "异常", "订单处理异常，需要人工介入"),
    
    /**
     * 6-已取消
     */
    CANCELLED(6, "已取消", "订单已取消");
    
    /**
     * 状态码
     */
    private final Integer code;
    
    /**
     * 状态名称
     */
    private final String name;
    
    /**
     * 状态描述
     */
    private final String description;
    
    OmsOrderStatus(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
    
    /**
     * 根据状态码获取枚举
     */
    public static OmsOrderStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OmsOrderStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
    
    /**
     * 判断是否可以流转到目标状态
     */
    public boolean canTransitionTo(OmsOrderStatus target) {
        if (target == null) {
            return false;
        }
        
        // 任何状态都可以流转到异常或取消
        if (target == EXCEPTION || target == CANCELLED) {
            return true;
        }
        
        // 正常流转: 待路由 -> 已路由 -> 已推送 -> 已完成
        switch (this) {
            case PENDING_ROUTING:
                return target == ROUTED;
            case ROUTED:
                return target == PUSHED;
            case PUSHED:
                return target == COMPLETED;
            case EXCEPTION:
                // 异常状态可以恢复到上一个正常状态
                return target == PENDING_ROUTING || target == ROUTED;
            case COMPLETED:
            case CANCELLED:
                // 已完成或已取消状态不允许再流转
                return false;
            default:
                return false;
        }
    }
}
