package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tb_org_member")
public class OrgMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String companyId;

    private String platformId;

    private String name;

    /** legal=法人, shareholder=股东 */
    private String role;

    private String ratio;

    private String remark;

    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
