package com.platform.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.system.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单Mapper接口
 *
 * @author platform
 * @since 2026-02-13
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据菜单编码查询菜单
     *
     * @param menuCode 菜单编码
     * @return 菜单信息
     */
    SysMenu selectByMenuCode(@Param("menuCode") String menuCode);

    /**
     * 查询用户的所有菜单（按权限过滤）
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);

    /**
     * 查询所有菜单树（包含父子关系）
     *
     * @return 菜单树列表
     */
    List<SysMenu> selectMenuTree();
}
