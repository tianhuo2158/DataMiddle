package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 财务日历（节假日权重）
 */
@Data
@TableName("tb_sales_calendar")
public class SalesCalendar {

    @TableId(type = IdType.AUTO)
    private Long id;

    private LocalDate calDate;
    private Integer fiscalYear;
    private Integer fiscalQuarter;
    private Integer fiscalMonth;
    private Integer fiscalWeek;
    private Integer weekDay;
    private Integer isHoliday;
    private Integer isWeekend;
    private String holidayName;
    private String dayType;
    private BigDecimal weightFactor;
    private Integer daysInMonth;
    private Integer daysInQuarter;
    private Integer daysInYear;
}
