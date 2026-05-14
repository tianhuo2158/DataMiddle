package com.platform.module.system.service;

import com.platform.module.system.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单 Service
 */
public interface SysMenuService {

    /**
     * 创建菜单
     */
    void create(SysMenu menu);

    /**
     * 更新菜单
     */
    void update(SysMenu menu);

    /**
     * 删除菜单（逻辑删除）
     */
    void delete(Long id);

    /**
     * 根据ID查询
     */
    SysMenu getById(Long id);

    /**
     * 获取菜单树
     */
    List<SysMenu> getMenuTree();

    /**
     * 根据用户ID获取菜单树（权限过滤）
     */
    List<SysMenu> getMenuTreeByUserId(Long userId);

    /**
     * 获取所有菜单列表
     */
    List<SysMenu> getAllList();
}
