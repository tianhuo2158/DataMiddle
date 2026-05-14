package com.platform.module.quality.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 不合格品单
 */
@Data
@TableName("tb_nonconforming_product")
public class NonconformingProduct implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String ncNo;                 // 不合格品单号
    private Long legalEntityId;          // 法人主体ID
    private Long warehouseId;            // 仓库ID
    private String sourceType;           // 来源类型
    private String sourceDocNo;          // 来源单据号
    private String checkNo;              // 关联质检单号
    private Long productId;              // 商品ID
    private String productCode;          // 商品编码
    private String productName;          // 商品名称
    private String batchNo;              // 批次号
    private BigDecimal ncQty;            // 不合格数量
    private String ncType;               // 不合格类型
    private Integer ncLevel;             // 不合格等级
    private String ncDescription;        // 不合格描述
    private Integer status;              // 状态: 1-待处理 2-处理中 3-待审核 4-已完成 5-已取消
    private Integer handleDecision;      // 处理决策: 1-返工 2-报废 3-让步接收 4-退货
    private String handlePerson;         // 处理人
    private LocalDateTime handleTime;    // 处理时间
    private String handleResult;         // 处理结果
    private BigDecimal handleCost;       // 处理成本
    private String auditPerson;          // 审核人
    private LocalDateTime auditTime;     // 审核时间
    private String responsibleDept;      // 责任部门
    private String responsiblePerson;    // 责任人
    private String photoUrls;            // 照片URLs
    private String remark;               // 备注
    private LocalDateTime createTime;    // 创建时间
    private LocalDateTime updateTime;    // 更新时间
}
