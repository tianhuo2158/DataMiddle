package com.platform.module.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 不合格品实体类
 */
@Data
@TableName("unqualified_product")
public class UnqualifiedProduct {
    
    /**
     * 不合格品ID
     */
    @TableId(value = "unqualified_id", type = IdType.AUTO)
    private Long unqualifiedId;
    
    /**
     * 质检单ID
     */
    private Long inspectionId;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 批次号
     */
    private String batchNo;
    
    /**
     * 不合格数量
     */
    private BigDecimal unqualifiedQty;
    
    /**
     * 不合格原因
     */
    private String unqualifiedReason;
    
    /**
     * 处理方式:1返工,2报废,3让步接收,4退货
     */
    private Integer handlingMethod;
    
    /**
     * 处理状态:1待处理,2处理中,3已完成
     */
    private Integer handlingStatus;
    
    /**
     * 处理人ID
     */
    private Long handlerId;
    
    /**
     * 处理人姓名
     */
    private String handlerName;
    
    /**
     * 处理时间
     */
    private LocalDateTime handlingTime;
    
    /**
     * 处理结果
     */
    private String handlingResult;
    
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
     * 创建人
     */
    private String createBy;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 更新人
     */
    private String updateBy;
}
