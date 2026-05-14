package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 实际销售流水（tb_sales_actual）
 */
@Data
@TableName("tb_sales_actual")
public class SalesActual {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer fiscalYear;
    private LocalDate saleDate;
    private String billNo;
    private String channelCode;
    private String skuCode;
    private String skuName;
    private String budgetGroup;
    private BigDecimal quantity;
    private BigDecimal amount;
    private String saleType;
}
