package com.platform.module.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.system.entity.SysRole;

import java.util.List;

/**
 * 系统角色 Service
 */
public interface SysRoleService {

    /**
     * 创建角色
     */
    void create(SysRole role);

    /**
     * 更新角色
     */
    void update(SysRole role);

    /**
     * 删除角色（逻辑删除）
     */
    void delete(Long id);

    /**
     * 根据ID查询
     */
    SysRole getById(Long id);

    /**
     * 分页查询
     */
    Page<SysRole> page(Long current, Long size, String roleName, String roleCode, Integer status);

    /**
     * 获取所有启用的角色列表
     */
    List<SysRole> getActiveList();

    /**
     * 分配权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 获取角色的权限ID列表
     */
    List<Long> getRolePermissionIds(Long roleId);
}
