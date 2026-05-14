package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存锁定表
 */
@Data
@TableName("stock_lock")
@Schema(description = "库存锁定")
public class StockLock implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "锁定单号")
    private String lockNo;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "锁定数量")
    private BigDecimal lockQty;

    @Schema(description = "已解锁数量")
    private BigDecimal unlockedQty;

    @Schema(description = "单据类型")
    private String docType;

    @Schema(description = "单据号")
    private String docNo;

    @Schema(description = "业务单据ID")
    private Long businessId;

    @Schema(description = "锁定类型: PICKING-拣货 ORDER-订单")
    private String lockType;

    @Schema(description = "锁定时间")
    private LocalDateTime lockTime;

    @Schema(description = "解锁时间")
    private LocalDateTime unlockTime;

    @Schema(description = "失效时间")
    private LocalDateTime expireTime;

    @Schema(description = "状态: 1-锁定中 2-已释放 3-已过期")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
