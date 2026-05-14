package com.platform.module.presale.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("festival_activity_template")
public class FestivalActivityTemplate {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String festivalCode;
    private String festivalName;
    private String festivalType;

    private String typicalDate;
    private Integer advanceDays;
    private String description;

    private BigDecimal defaultDepositRatio;
    private Integer defaultAdvanceDays;
    private Integer defaultPresaleDays;
    private BigDecimal suggestedQuotaFactor;

    private Integer isEnabled;

    @TableLogic
    private Integer isDeleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
