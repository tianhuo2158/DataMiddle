package com.platform.module.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 权限实体类
 * 表名: sys_permission
 * 
 * @author platform
 * @since 2026-02-13
 */
@Data
@TableName("sys_permission")
@Schema(description = "权限")
public class SysPermission implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "权限编码（唯一，如: user:create）")
    private String permissionCode;

    @Schema(description = "权限名称")
    private String permissionName;

    @Schema(description = "资源类型: menu-菜单 button-按钮 api-接口")
    private String resourceType;

    @Schema(description = "API路径（resource_type=api时必填）")
    private String url;

    @Schema(description = "HTTP方法（GET/POST/PUT/DELETE）")
    private String method;

    @Schema(description = "父权限ID（0表示顶级）")
    private Long parentId;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "状态: 0-禁用 1-启用")
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建人")
    private String createBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新人")
    private String updateBy;

    @TableLogic
    @Schema(description = "逻辑删除: 0-否 1-是")
    private Integer isDeleted;
}
