package com.platform.module.quality.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 质检单主表
 */
@Data
@TableName("tb_quality_check")
public class QualityCheck implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String checkNo;              // 质检单号
    private Long legalEntityId;          // 法人主体ID
    private Long warehouseId;            // 仓库ID
    private Integer checkType;           // 质检类型: 1-入库质检 2-出库质检 3-过程质检 4-抽检
    private String sourceDocType;        // 源单据类型
    private String sourceDocNo;          // 源单据号
    private Integer status;              // 状态: 1-待质检 2-质检中 3-待审核 4-已完成 5-已取消
    private Integer totalItems;          // 质检项目数
    private Integer checkedItems;        // 已检项目数
    private Integer qualifiedItems;      // 合格项目数
    private Integer unqualifiedItems;    // 不合格项目数
    private Integer checkResult;         // 质检结果: 1-合格 2-不合格 3-部分合格
    private LocalDateTime planCheckTime; // 计划质检时间
    private LocalDateTime actualCheckTime; // 实际质检时间
    private String checker;              // 质检员
    private Integer checkDuration;       // 质检耗时(分钟)
    private String auditPerson;          // 审核人
    private LocalDateTime auditTime;     // 审核时间
    private String remark;               // 备注
    private LocalDateTime createTime;    // 创建时间
    private LocalDateTime updateTime;    // 更新时间
}
