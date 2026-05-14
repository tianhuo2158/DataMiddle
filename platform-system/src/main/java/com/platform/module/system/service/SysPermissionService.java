package com.platform.module.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.system.entity.SysPermission;

import java.util.List;

/**
 * 系统权限 Service
 */
public interface SysPermissionService {

    /**
     * 创建权限
     */
    void create(SysPermission permission);

    /**
     * 更新权限
     */
    void update(SysPermission permission);

    /**
     * 删除权限（逻辑删除）
     */
    void delete(Long id);

    /**
     * 根据ID查询
     */
    SysPermission getById(Long id);

    /**
     * 分页查询
     */
    Page<SysPermission> page(Long current, Long size, String permissionName, String permissionCode, Integer status);

    /**
     * 获取所有启用的权限列表
     */
    List<SysPermission> getActiveList();

    /**
     * 获取所有权限列表（包含禁用）
     */
    List<SysPermission> getAllList();

    /**
     * 根据用户ID获取权限列表
     */
    List<SysPermission> getByUserId(Long userId);
}
