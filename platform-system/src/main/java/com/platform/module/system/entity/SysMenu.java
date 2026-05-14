package com.platform.module.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 菜单实体类
 * 表名: sys_menu
 * 
 * @author platform
 * @since 2026-02-13
 */
@Data
@TableName("sys_menu")
@Schema(description = "菜单")
public class SysMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "菜单编码（唯一）")
    private String menuCode;

    @Schema(description = "菜单名称")
    private String menuName;

    @Schema(description = "菜单类型: 1-目录 2-菜单 3-按钮")
    private Integer menuType;

    @Schema(description = "父菜单ID（0表示顶级）")
    private Long parentId;

    @Schema(description = "路由路径")
    private String path;

    @Schema(description = "组件路径")
    private String component;

    @Schema(description = "菜单图标")
    private String icon;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "是否可见: 0-隐藏 1-显示")
    private Integer visible;

    @Schema(description = "状态: 0-禁用 1-启用")
    private Integer status;

    @Schema(description = "关联的权限ID")
    private Long permissionId;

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

    @TableField(exist = false)
    @Schema(description = "子菜单列表")
    private java.util.List<SysMenu> children;
}
