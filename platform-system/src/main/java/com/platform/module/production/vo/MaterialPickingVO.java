package com.platform.module.production.vo;

import com.platform.module.production.entity.MaterialPickingItem;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 生产领料单视图对象
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
public class MaterialPickingVO {

    private Long id;
    private String pickingNo;
    private Long orderId;
    private String orderNo;
    private Long warehouseId;
    private String warehouseName;
    private Long legalEntityId;
    private Integer status;
    private String statusName;
    private String picker;
    private String auditor;
    private LocalDateTime auditTime;
    private String outboundPerson;
    private LocalDateTime outboundTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 领料明细（详情接口时填充） */
    private List<MaterialPickingItem> items;

    public String getStatusName() {
        if (status == null) return "";
        return switch (status) {
            case 1 -> "待审核";
            case 2 -> "已审核";
            case 3 -> "已出库";
            case 4 -> "已取消";
            default -> "未知";
        };
    }
}
