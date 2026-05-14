package com.platform.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.exception.BusinessException;
import com.platform.module.system.entity.SysDept;
import com.platform.module.system.mapper.SysDeptMapper;
import com.platform.module.system.service.SysDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统部门 Service实现
 */
@Service
public class SysDeptServiceImpl implements SysDeptService {

    @Autowired
    private SysDeptMapper sysDeptMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysDept dept) {
        sysDeptMapper.insert(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysDept dept) {
        sysDeptMapper.updateById(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        // 检查是否有子部门
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDept::getParentId, id);
        if (sysDeptMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("存在子部门，无法删除");
        }
        sysDeptMapper.deleteById(id);
    }

    @Override
    public SysDept getById(Long id) {
        return sysDeptMapper.selectById(id);
    }

    @Override
    public List<SysDept> getDeptTree() {
        List<SysDept> allDepts = sysDeptMapper.selectList(null);
        return buildTree(allDepts, 0L);
    }

    @Override
    public List<SysDept> getActiveList() {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDept::getStatus, 1);
        wrapper.orderByAsc(SysDept::getSortOrder);
        return sysDeptMapper.selectList(wrapper);
    }

    /**
     * 构建部门树
     */
    private List<SysDept> buildTree(List<SysDept> depts, Long parentId) {
        List<SysDept> tree = new ArrayList<>();
        for (SysDept dept : depts) {
            if (dept.getParentId().equals(parentId)) {
                List<SysDept> children = buildTree(depts, dept.getId());
                dept.setChildren(children);
                tree.add(dept);
            }
        }
        return tree.stream()
                .sorted((d1, d2) -> d1.getSortOrder().compareTo(d2.getSortOrder()))
                .collect(Collectors.toList());
    }
}
