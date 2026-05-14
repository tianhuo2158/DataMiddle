package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会员标签定义表
 * 标签分三层：L1系统自动标签、L2 RFM分层、L3运营手动标签
 */
@Data
@TableName("member_tag")
public class MemberTag {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 标签编码（唯一，如：CONSUMPTION_HIGH、RFM_VIP、MANUAL_BIG_CUSTOMER）
     */
    private String tagCode;

    /**
     * 标签名称（如：高消费能力、VIP高价值客户）
     */
    private String tagName;

    /**
     * 标签层级：L1-系统自动 L2-RFM分层 L3-运营手动
     */
    private String tagLevel;

    /**
     * 标签分类：CONSUMPTION/FREQUENCY/PREFERENCE/LIFECYCLE/RFM/FESTIVAL/MANUAL
     */
    private String tagCategory;

    /**
     * 标签描述
     */
    private String description;

    /**
     * 标签颜色（前端显示）
     */
    private String tagColor;

    /**
     * 是否启用：1-是 0-否
     */
    private Integer isEnabled;

    /**
     * 排序
     */
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
