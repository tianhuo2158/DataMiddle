package com.platform.module.system.service;

import com.platform.module.system.entity.SysDept;

import java.util.List;

/**
 * 系统部门 Service
 */
public interface SysDeptService {

    /**
     * 创建部门
     */
    void create(SysDept dept);

    /**
     * 更新部门
     */
    void update(SysDept dept);

    /**
     * 删除部门（逻辑删除）
     */
    void delete(Long id);

    /**
     * 根据ID查询
     */
    SysDept getById(Long id);

    /**
     * 获取部门树
     */
    List<SysDept> getDeptTree();

    /**
     * 获取所有启用的部门列表
     */
    List<SysDept> getActiveList();
}
