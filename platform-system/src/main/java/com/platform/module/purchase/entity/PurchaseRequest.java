package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购申请单实体类
 */
@Data
@TableName("tb_purchase_request")
public class PurchaseRequest {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 申请单号，格式：PR+yyyyMMdd+序号
     */
    private String requestNo;
    
    /**
     * 申请日期
     */
    private LocalDateTime requestDate;
    
    /**
     * 申请部门
     */
    private String requestDept;
    
    /**
     * 申请人
     */
    private String requestPerson;
    
    /**
     * 申请原因
     */
    private String requestReason;
    
    /**
     * 供应商ID
     */
    private Long supplierId;
    
    /**
     * 供应商名称
     */
    private String supplierName;
    
    /**
     * 申请总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 申请状态：
     * 0-待审批
     * 1-已审批
     * 2-已拒绝
     * 3-已取消
     * 4-已转订单
     */
    private Integer requestStatus;
    
    /**
     * 审批人
     */
    private String approver;
    
    /**
     * 审批时间
     */
    private LocalDateTime approveTime;
    
    /**
     * 审批备注
     */
    private String approveRemark;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 法人主体ID
     */
    private Long legalEntityId;
    
    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    /**
     * 删除标记：0-未删除 1-已删除
     */
    @TableLogic
    private Integer isDeleted;
    
    /**
     * 乐观锁版本号
     */
    @Version
    private Integer version;
    
    // ============================================================
    // 便捷方法
    // ============================================================
    
    /**
     * 是否待审批
     */
    public boolean isPending() {
        return this.requestStatus != null && this.requestStatus == 0;
    }
    
    /**
     * 是否已审批
     */
    public boolean isApproved() {
        return this.requestStatus != null && this.requestStatus == 1;
    }
    
    /**
     * 是否已拒绝
     */
    public boolean isRejected() {
        return this.requestStatus != null && this.requestStatus == 2;
    }
    
    /**
     * 是否已取消
     */
    public boolean isCancelled() {
        return this.requestStatus != null && this.requestStatus == 3;
    }
    
    /**
     * 是否已转订单
     */
    public boolean isConverted() {
        return this.requestStatus != null && this.requestStatus == 4;
    }
    
    /**
     * 是否可以审批
     */
    public boolean canApprove() {
        return isPending();
    }
    
    /**
     * 是否可以转订单
     */
    public boolean canConvert() {
        return isApproved();
    }
}
