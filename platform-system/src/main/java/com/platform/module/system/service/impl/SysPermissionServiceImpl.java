package com.platform.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.system.entity.SysPermission;
import com.platform.module.system.mapper.SysPermissionMapper;
import com.platform.module.system.service.SysPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 系统权限 Service实现
 */
@Service
public class SysPermissionServiceImpl implements SysPermissionService {

    @Autowired
    private SysPermissionMapper sysPermissionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysPermission permission) {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getPermissionCode, permission.getPermissionCode());
        if (sysPermissionMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("权限编码已存在");
        }
        sysPermissionMapper.insert(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysPermission permission) {
        sysPermissionMapper.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        sysPermissionMapper.deleteById(id);
    }

    @Override
    public SysPermission getById(Long id) {
        return sysPermissionMapper.selectById(id);
    }

    @Override
    public Page<SysPermission> page(Long current, Long size, String permissionName, String permissionCode, Integer status) {
        Page<SysPermission> page = new Page<>(current, size);
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(permissionName)) {
            wrapper.like(SysPermission::getPermissionName, permissionName);
        }
        if (StringUtils.hasText(permissionCode)) {
            wrapper.like(SysPermission::getPermissionCode, permissionCode);
        }
        if (status != null) {
            wrapper.eq(SysPermission::getStatus, status);
        }
        wrapper.orderByDesc(SysPermission::getCreateTime);
        return sysPermissionMapper.selectPage(page, wrapper);
    }

    @Override
    public List<SysPermission> getActiveList() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getStatus, 1);
        wrapper.orderByAsc(SysPermission::getSortOrder);
        return sysPermissionMapper.selectList(wrapper);
    }

    @Override
    public List<SysPermission> getAllList() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysPermission::getSortOrder);
        return sysPermissionMapper.selectList(wrapper);
    }

    @Override
    public List<SysPermission> getByUserId(Long userId) {
        // 暂时返回所有权限（待实现权限过滤）
        return getActiveList();
    }
}
