package com.platform.module.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.system.entity.SysUser;

import java.util.List;

/**
 * 系统用户 Service
 */
public interface SysUserService {

    /**
     * 创建用户
     */
    void create(SysUser user);

    /**
     * 更新用户
     */
    void update(SysUser user);

    /**
     * 删除用户（逻辑删除）
     */
    void delete(Long id);

    /**
     * 根据ID查询
     */
    SysUser getById(Long id);

    /**
     * 根据用户名查询
     */
    SysUser getByUsername(String username);

    /**
     * 分页查询
     */
    Page<SysUser> page(Long current, Long size, String username, String realName, Integer status, Long deptId);

    /**
     * 重置密码
     */
    void resetPassword(Long id, String newPassword);

    /**
     * 启用/禁用用户
     */
    void updateStatus(Long id, Integer status);

    /**
     * 分配角色
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户的角色列表
     */
    List<Long> getUserRoleIds(Long userId);
}
