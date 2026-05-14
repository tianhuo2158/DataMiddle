package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 销售出库单实体类
 * 
 * @author AI Assistant
 * @date 2026-02-10
 */
@Data
@TableName("tb_sales_outbound_order")
public class SalesOutboundOrder {

    /**
     * 出库单ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 出库单号（OUT + yyyyMMdd + 4位流水号）
     */
    private String outboundNo;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 出库类型：1-销售出库
     */
    private Integer outboundType;

    /**
     * 出库状态：PENDING-待审核, AUDITED-已审核, COMPLETED-已出库, CANCELLED-已取消
     */
    private String status;

    /**
     * 总数量
     */
    private Integer totalQuantity;

    /**
     * 审核人
     */
    private String auditUser;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 出库人
     */
    private String outboundUser;

    /**
     * 出库时间
     */
    private LocalDateTime outboundTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人
     */
    private String createBy;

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
}
