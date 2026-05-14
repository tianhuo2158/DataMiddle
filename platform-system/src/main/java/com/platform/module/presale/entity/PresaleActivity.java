package com.platform.module.presale.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("presale_activity")
public class PresaleActivity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String activityNo;
    private String activityName;
    private String activityType;

    private LocalDateTime depositStart;
    private LocalDateTime depositEnd;
    private LocalDateTime balanceStart;
    private LocalDateTime balanceEnd;
    private LocalDateTime shipStart;
    private LocalDateTime shipEnd;

    private BigDecimal depositAmount;
    private BigDecimal depositRatio;

    private Long virtualWarehouseId;
    private Integer totalPresaleQty;
    private Integer currentPresaleQty;

    private String festivalTag;
    private LocalDate festivalDate;
    private String description;

    private String status;
    private Long legalEntityId;

    @TableLogic
    private Integer isDeleted;
    @Version
    private Integer version;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
