package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预算目标（多层级：年/季/月/周/天）
 */
@Data
@TableName("tb_budget_target")
public class BudgetTarget {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer fiscalYear;
    /** 时间层级：1=年 2=季 3=月 4=周 5=天 */
    private Integer timeLevel;
    private String timeKey;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String budgetGroup;
    private String channelCode;
    private BigDecimal targetAmount;
    /** 目标销量（SKU级别使用） */
    private Integer targetQty;
    /** SKU编码（null表示品类汇总级） */
    private String skuCode;
    private BigDecimal weightFactor;
    private String dayType;
    private String festivalName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
