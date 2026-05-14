package com.platform.module.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 质检单实体类
 */
@Data
@TableName("quality_inspection")
public class QualityInspection {
    
    /**
     * 质检单ID
     */
    @TableId(value = "inspection_id", type = IdType.AUTO)
    private Long inspectionId;
    
    /**
     * 质检单号
     */
    private String inspectionNo;
    
    /**
     * 批次ID
     */
    private Long batchId;
    
    /**
     * 批次号
     */
    private String batchNo;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品编码
     */
    private String productCode;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 仓库ID
     */
    private Long warehouseId;
    
    /**
     * 质检类型:1采购入库,2生产入库,3退货入库
     */
    private Integer inspectionType;
    
    /**
     * 质检数量
     */
    private BigDecimal inspectionQty;
    
    /**
     * 合格数量
     */
    private BigDecimal qualifiedQty;
    
    /**
     * 不合格数量
     */
    private BigDecimal unqualifiedQty;
    
    /**
     * 质检状态:1待质检,2质检中,3已完成,4已审核
     */
    private Integer inspectionStatus;
    
    /**
     * 质检员ID
     */
    private Long inspectorId;
    
    /**
     * 质检员姓名
     */
    private String inspectorName;
    
    /**
     * 质检时间
     */
    private LocalDateTime inspectionTime;
    
    /**
     * 审核人ID
     */
    private Long auditorId;
    
    /**
     * 审核人姓名
     */
    private String auditorName;
    
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    
    /**
     * 审核结果:1通过,2不通过
     */
    private Integer auditResult;
    
    /**
     * 审核备注
     */
    private String auditRemark;
    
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
