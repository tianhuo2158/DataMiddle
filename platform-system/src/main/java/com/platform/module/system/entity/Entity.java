package com.platform.module.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 法人主体实体类
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@TableName("sys_entity")
public class Entity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 法人主体编码 */
    private String entityCode;

    /** 法人主体名称 */
    private String entityName;

    /** 主体类型: 1-生产型 2-贸易型 */
    private Integer entityType;

    /** 纳税人识别号 */
    private String taxNo;

    /** 法定代表人 */
    private String legalPerson;

    /** 联系电话 */
    private String contactPhone;

    /** 注册地址 */
    private String address;

    /** 状态: 0-停用 1-启用 */
    private Integer status;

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
