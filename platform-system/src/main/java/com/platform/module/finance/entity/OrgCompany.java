package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tb_org_company")
public class OrgCompany {

    @TableId(type = IdType.INPUT)
    private String id;

    private String platformId;

    private String code;

    private String name;

    private String type;

    private String business;

    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
