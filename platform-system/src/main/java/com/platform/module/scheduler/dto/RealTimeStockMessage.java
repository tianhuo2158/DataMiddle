package com.platform.module.scheduler.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 实时库存消息DTO
 * 
 * @author platform
 * @since 2026-01-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "实时库存消息")
public class RealTimeStockMessage {
    
    @Schema(description = "商品编码")
    private String productCode;
    
    @Schema(description = "商品名称")
    private String productName;
    
    @Schema(description = "仓库编码")
    private String warehouseCode;
    
    @Schema(description = "仓库名称")
    private String warehouseName;
    
    @Schema(description = "批次号")
    private String batchNo;
    
    @Schema(description = "变动前数量")
    private BigDecimal beforeQuantity;
    
    @Schema(description = "变动数量")
    private BigDecimal changeQuantity;
    
    @Schema(description = "变动后数量")
    private BigDecimal afterQuantity;
    
    @Schema(description = "可用数量")
    private BigDecimal availableQuantity;
    
    @Schema(description = "锁定数量")
    private BigDecimal lockedQuantity;
    
    @Schema(description = "变动类型: IN-入库, OUT-出库, TRANSFER-调拨, ADJUST-调整")
    private String changeType;
    
    @Schema(description = "业务单号")
    private String billNo;
    
    @Schema(description = "业务类型")
    private String businessType;
    
    @Schema(description = "变动时间")
    private LocalDateTime changeTime;
    
    @Schema(description = "操作人")
    private String operator;
    
    @Schema(description = "事件ID")
    private String eventId;
}
