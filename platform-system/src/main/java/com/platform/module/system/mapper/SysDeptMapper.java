package com.platform.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.system.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部门Mapper接口
 *
 * @author platform
 * @since 2026-02-13
 */
@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {

    /**
     * 根据部门编码查询部门
     *
     * @param deptCode 部门编码
     * @return 部门信息
     */
    SysDept selectByDeptCode(@Param("deptCode") String deptCode);

    /**
     * 查询部门树（包含父子关系）
     *
     * @return 部门树列表
     */
    List<SysDept> selectDeptTree();

    /**
     * 查询子部门ID列表（包含自己）
     *
     * @param deptId 部门ID
     * @return 子部门ID列表
     */
    List<Long> selectChildDeptIds(@Param("deptId") Long deptId);
}
