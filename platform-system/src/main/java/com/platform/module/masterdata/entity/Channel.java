package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 渠道主数据实体类
 *
 * @author platform
 * @since 2026-04-13
 */
@Data
@TableName("tb_dim_channel")
public class Channel implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 渠道编码（唯一标识，如KXL/DS/TM/JD） */
    private String channelCode;

    /** 渠道名称（如：克西路店/私域+抖音/天猫商城） */
    private String channelName;

    /** 渠道类型：OFFLINE-线下门店, ONLINE-线上平台 */
    private String channelType;

    /** 平台名称（线上平台适用，如：天猫、京东、今日头条、小红书、美团、淘宝闪购） */
    private String channelPlatform;

    /** 区域/地区（线下门店适用，如：乌鲁木齐市） */
    private String region;

    /** 对接状态：0-未对接, 1-已对接 */
    private Integer dockingStatus;

    /** 对接说明（API对接方式、账号信息等） */
    private String dockingRemark;

    /** 排序序号（越小越靠前） */
    private Integer sortOrder;

    /** 状态：0-停用, 1-启用 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 创建人 */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 更新人 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /** 逻辑删除 */
    @TableLogic
    private Integer isDeleted;
}
