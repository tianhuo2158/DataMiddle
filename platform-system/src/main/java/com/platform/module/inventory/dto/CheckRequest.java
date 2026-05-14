package com.platform.module.inventory.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 盘点申请请求
 */
@Data
public class CheckRequest {
    
    /** 法人主体ID */
    private Long legalEntityId;
    
    /** 仓库ID */
    private Long warehouseId;
    
    /** 盘点类型: 1-全盘 2-抽盘 3-动碰盘点 */
    private Integer checkType;
    
    /** 计划开始时间 */
    private LocalDateTime planStartTime;
    
    /** 计划结束时间 */
    private LocalDateTime planEndTime;
    
    /** 创建人 */
    private String createPerson;
    
    /** 盘点人(多个用逗号分隔) */
    private String checkPerson;
    
    /** 备注 */
    private String remark;
    
    /** 抽盘商品ID列表(仅抽盘时需要) */
    private List<Long> productIds;
}
