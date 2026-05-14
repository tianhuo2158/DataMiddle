package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Member Level Entity
 * Table: tb_member_level
 */
@Data
@TableName("tb_member_level")
public class MallMemberLevel implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Primary Key ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** Group Code */
    @TableField("sJTBM")
    private String groupCode;

    /** Level Code */
    @TableField("sLevelCode")
    private String levelCode;

    /** Level Name */
    @TableField("sLevelName")
    private String levelName;

    /** Min Points Required */
    @TableField("iMinPoints")
    private Integer minPoints;

    /** Max Points (NULL = No limit) */
    @TableField("iMaxPoints")
    private Integer maxPoints;

    /** Discount Rate: 0.9=10% off */
    @TableField("dDiscount")
    private BigDecimal discount;

    /** Points Rate: 1.5=150% */
    @TableField("dPointsRate")
    private BigDecimal pointsRate;

    /** Birthday Month Bonus */
    @TableField("iBirthDayBonus")
    private Integer birthDayBonus;

    /** Privileges (JSON) */
    @TableField("sPrivileges")
    private String privileges;

    /** Level Order: 0=Ordinary,1=Silver,2=Gold,3=Platinum,4=Diamond */
    @TableField("iLevel")
    private Integer level;

    /** Icon URL */
    @TableField("sIconUrl")
    private String iconUrl;

    /** Background Color */
    @TableField("sBackgroundColor")
    private String backgroundColor;

    /** Status: 1=Enabled,0=Disabled */
    @TableField("iXTSY")
    private Integer status;

    /** Remark */
    @TableField("sBZ")
    private String remark;

    /** Create Time */
    @TableField(value = "dCJSJ", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** Update Time */
    @TableField(value = "dXGSJ", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
