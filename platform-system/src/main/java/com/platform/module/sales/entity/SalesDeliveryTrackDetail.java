package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 销售发货物流轨迹明细表
 */
@Data
@TableName("sales_delivery_track_detail")
public class SalesDeliveryTrackDetail {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 物流跟踪ID
     */
    private Long trackId;
    
    /**
     * 发货单ID
     */
    private Long deliveryId;
    
    /**
     * 物流单号
     */
    private String trackingNo;
    
    /**
     * 轨迹时间
     */
    private LocalDateTime trackTime;
    
    /**
     * 轨迹位置
     */
    private String location;
    
    /**
     * 轨迹描述
     */
    private String description;
    
    /**
     * 轨迹状态：0-待揽收，1-已揽收，2-在途，3-到达网点，4-派送中，5-已签收，6-问题件
     */
    private Integer trackStatus;
    
    /**
     * 操作人（物流人员）
     */
    private String operator;
    
    /**
     * 操作人电话
     */
    private String operatorPhone;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    private Integer isDeleted;
}
