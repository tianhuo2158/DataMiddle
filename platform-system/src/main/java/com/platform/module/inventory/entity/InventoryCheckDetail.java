package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存盘点单明细实体
 */
@Data
@TableName("inv_inventory_check_detail")
public class InventoryCheckDetail {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 盘点单ID */
    private Long checkId;
    
    /** 盘点单号 */
    private String checkNo;
    
    /** 商品ID */
    private Long productId;
    
    /** 商品编码 */
    private String productCode;
    
    /** 商品名称 */
    private String productName;
    
    /** 批次号 */
    private String batchNo;
    
    /** 账面数量 */
    private BigDecimal bookQty;
    
    /** 实盘数量 */
    private BigDecimal actualQty;
    
    /** 差异数量 */
    private BigDecimal diffQty;
    
    /** 差异类型: 1-盘盈 2-盘亏 3-正常 */
    private Integer diffType;
    
    /** 单位成本 */
    private BigDecimal unitCost;
    
    /** 差异金额 */
    private BigDecimal diffAmount;
    
    /** 盘点人 */
    private String checkPerson;
    
    /** 盘点时间 */
    private LocalDateTime checkTime;
    
    /** 状态: 1-待盘点 2-已盘点 3-有差异 4-已处理 */
    private Integer status;
    
    /** 备注 */
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
