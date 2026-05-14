package com.platform.module.system.controller;

import com.platform.common.result.Result;
import com.platform.module.system.entity.SysMenu;
import com.platform.module.system.service.SysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统菜单管理 Controller
 */
@Slf4j
@Tag(name = "系统菜单管理")
@RestController
@RequestMapping("/system/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    @Operation(summary = "创建菜单")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody SysMenu menu) {
        sysMenuService.create(menu);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    @Operation(summary = "更新菜单")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody SysMenu menu) {
        sysMenuService.update(menu);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    @Operation(summary = "删除菜单")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        SysMenu menu = sysMenuService.getById(id);
        return Result.success("查询成功", menu);
    }

    @Operation(summary = "获取菜单树")
    @GetMapping("/tree")
    public Result<List<SysMenu>> getMenuTree() {
        List<SysMenu> tree = sysMenuService.getMenuTree();
        return Result.success("查询成功", tree);
    }

    @Operation(summary = "根据用户ID获取菜单树")
    @GetMapping("/tree/user/{userId}")
    public Result<List<SysMenu>> getMenuTreeByUserId(@PathVariable Long userId) {
        List<SysMenu> tree = sysMenuService.getMenuTreeByUserId(userId);
        return Result.success("查询成功", tree);
    }

    @Operation(summary = "获取所有菜单列表")
    @GetMapping("/list")
    public Result<List<SysMenu>> getAllList() {
        List<SysMenu> list = sysMenuService.getAllList();
        return Result.success("查询成功", list);
    }
}
